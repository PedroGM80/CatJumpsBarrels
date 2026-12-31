package dev.pgm.game.data.remote

import dev.pgm.game.data.storage.DataStorage
import dev.pgm.game.domain.repository.GlobalScoreRepository
import dev.pgm.game.domain.services.TimeProvider
import dev.pgm.game.model.dto.HighScoreDto
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Ranking mundial en Firebase por REST (Auth anónima + Firestore), igual en Android,
 * escritorio y web. Cada jugador tiene una fila con su mejor puntuación:
 * `scores/{uid}` = {name, score, uid, at}. Las reglas están en firebase/firestore.rules.
 *
 * Leer el ranking no necesita cuenta; la cuenta anónima solo se crea al subir una puntuación.
 */
class FirebaseGlobalScoreRepository(
    private val timeProvider: TimeProvider,
    private val apiKey: String = FirebaseConfig.API_KEY,
    private val projectId: String = FirebaseConfig.PROJECT_ID,
) : GlobalScoreRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val client by lazy {
        createHttpClient {
            install(HttpTimeout) { requestTimeoutMillis = 10_000 }
            expectSuccess = false
        }
    }
    private var idToken: String? = null
    private var tokenExpiresAt = 0L

    override val isEnabled: Boolean get() = apiKey.isNotBlank() && projectId.isNotBlank()

    private val docs get() = "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents"

    override suspend fun submitBest(playerName: String, score: Int): Boolean = runCatching {
        if (!isEnabled || score <= sentBest()) return false
        val uid = ensureAuth() ?: return false
        val body = buildJsonObject {
            putJsonObject("fields") {
                putJsonObject("name") { put("stringValue", cleanName(playerName)) }
                putJsonObject("score") { put("integerValue", score.toString()) }
                putJsonObject("uid") { put("stringValue", uid) }
                putJsonObject("at") { put("timestampValue", isoUtc(timeProvider.currentTimeMillis())) }
            }
        }
        val response = client.patch("$docs/scores/$uid") {
            header("Authorization", "Bearer $idToken")
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }
        if (response.status.isSuccess()) {
            DataStorage.write(KEY_SENT, score.toString())
            true
        } else false
    }.getOrDefault(false)

    override suspend fun top(limit: Int): List<HighScoreDto> = runCatching {
        if (!isEnabled) return emptyList()
        val query = buildJsonObject {
            putJsonObject("structuredQuery") {
                putJsonArray("from") { add(buildJsonObject { put("collectionId", "scores") }) }
                putJsonArray("orderBy") {
                    add(buildJsonObject {
                        putJsonObject("field") { put("fieldPath", "score") }
                        put("direction", "DESCENDING")
                    })
                }
                put("limit", limit)
            }
        }
        val response = postJson("$docs:runQuery", query)
        if (!response.status.isSuccess()) return emptyList()
        val rows = json.parseToJsonElement(response.bodyAsText()) as? JsonArray ?: return emptyList()
        rows.mapNotNull { row ->
            val fields = (row as? JsonObject)?.get("document")?.jsonObject?.get("fields")?.jsonObject
                ?: return@mapNotNull null
            HighScoreDto(
                playerName = fields.value("name", "stringValue") ?: "?",
                score = fields.value("score", "integerValue")?.toIntOrNull() ?: 0,
                timestamp = 0L,
            )
        }
    }.getOrDefault(emptyList())

    /** Sesión anónima: la primera vez crea la cuenta; luego la renueva con el refresh token. */
    private suspend fun ensureAuth(): String? {
        val session = DataStorage.read(KEY_SESSION)?.let { runCatching { json.parseToJsonElement(it).jsonObject }.getOrNull() }
        val uid = session?.get("uid")?.jsonPrimitive?.content
        if (idToken != null && uid != null && timeProvider.currentTimeMillis() < tokenExpiresAt - 60_000) return uid
        val refresh = session?.get("refresh")?.jsonPrimitive?.content
        if (refresh != null) {
            val response = postJson(
                "https://securetoken.googleapis.com/v1/token?key=$apiKey",
                buildJsonObject { put("grant_type", "refresh_token"); put("refresh_token", refresh) },
            )
            if (response.status.isSuccess()) {
                val data = json.parseToJsonElement(response.bodyAsText()).jsonObject
                return store(data.text("id_token"), data.text("expires_in"), data.text("user_id"), data.text("refresh_token"))
            }
        }
        val response = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey",
            buildJsonObject { put("returnSecureToken", true) },
        )
        if (!response.status.isSuccess()) return null
        val data = json.parseToJsonElement(response.bodyAsText()).jsonObject
        return store(data.text("idToken"), data.text("expiresIn"), data.text("localId"), data.text("refreshToken"))
    }

    private fun store(token: String, expiresIn: String, uid: String, refresh: String): String {
        idToken = token
        tokenExpiresAt = timeProvider.currentTimeMillis() + (expiresIn.toLongOrNull() ?: 3600L) * 1000L
        DataStorage.write(KEY_SESSION, buildJsonObject { put("uid", uid); put("refresh", refresh) }.toString())
        return uid
    }

    private suspend fun postJson(url: String, body: JsonObject): HttpResponse = client.post(url) {
        contentType(ContentType.Application.Json)
        setBody(body.toString())
    }

    private fun sentBest(): Int = DataStorage.read(KEY_SENT)?.toIntOrNull() ?: 0

    private fun JsonObject.value(key: String, type: String): String? =
        ((get(key) as? JsonObject)?.get(type) as? JsonPrimitive)?.content

    private fun JsonObject.text(key: String): String = (get(key) as? JsonPrimitive)?.content.orEmpty()

    companion object {
        private const val KEY_SESSION = "firebase_session"
        private const val KEY_SENT = "global_best_sent"
        const val MAX_NAME = 12

        /** Letras, números y espacios, en mayúsculas y cortado (como en la tabla local). */
        fun cleanName(name: String): String =
            name.trim().uppercase().filter { it.isLetterOrDigit() || it == ' ' }.take(MAX_NAME).trim().ifBlank { "PLAYER" }

        /** Milisegundos desde 1970 a RFC 3339 en UTC, sin dependencias de fecha. */
        fun isoUtc(millis: Long): String {
            val days = millis.floorDiv(86_400_000L)
            val secOfDay = millis.mod(86_400_000L) / 1000L
            // Días a fecha civil (algoritmo de Howard Hinnant).
            val z = days + 719_468
            val era = (if (z >= 0) z else z - 146_096) / 146_097
            val doe = z - era * 146_097
            val yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = if (mp < 10) mp + 3 else mp - 9
            val y = yoe + era * 400 + if (m <= 2) 1 else 0
            fun two(n: Long) = n.toString().padStart(2, '0')
            return "$y-${two(m)}-${two(d)}T${two(secOfDay / 3600)}:${two(secOfDay / 60 % 60)}:${two(secOfDay % 60)}Z"
        }
    }
}

/**
 * Proyecto de Firebase de CatJumpBarrels. La API key web de Firebase no es secreta: va dentro del
 * juego en todas las plataformas. Está restringida en Google Cloud a Identity Toolkit, Secure Token
 * y Firestore, y lo que protege los datos son las reglas de firebase/firestore.rules.
 */
object FirebaseConfig {
    // nosemgrep: clave web pública de Firebase, restringida por API (ver arriba)
    const val API_KEY: String = "AIzaSyBAwfxkDrkTziTmq6rY6zVhQ4Nz8DciGt8"
    const val PROJECT_ID: String = "catjump-teckelsoft"
}
