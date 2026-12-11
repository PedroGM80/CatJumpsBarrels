package dev.pgm.game.data.storage

import kotlin.js.JsAny

/** Subconjunto de la API Storage del navegador; válido para Kotlin/JS y Kotlin/Wasm. */
private external interface WebStorage : JsAny {
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
    fun removeItem(key: String)
}

@JsName("localStorage")
private external val browserLocalStorage: WebStorage

/**
 * Almacenamiento en localStorage. Si el navegador lo bloquea (modo privado,
 * iframe con cookies de terceros desactivadas…) el juego sigue funcionando sin guardar.
 */
actual object DataStorage {

    private const val PREFIX = "catjumpbarrels_"

    actual fun read(key: String): String? =
        runCatching { browserLocalStorage.getItem(PREFIX + key) ?: browserLocalStorage.getItem(key) }.getOrNull()

    actual fun write(key: String, data: String) {
        runCatching { browserLocalStorage.setItem(PREFIX + key, data) }
    }

    actual fun delete(key: String) {
        runCatching {
            browserLocalStorage.removeItem(PREFIX + key)
            browserLocalStorage.removeItem(key)
        }
    }

    actual fun exists(key: String): Boolean = read(key) != null
}
