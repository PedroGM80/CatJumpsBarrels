package dev.pgm.game.data.remote

import dev.pgm.game.domain.services.SystemTimeProvider
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Prueba contra el Firebase real. Solo corre con CATJUMP_E2E=1 (deja una fila «E2E» que hay que borrar).
 * Ejecutar: CATJUMP_E2E=1 ./gradlew :data:jvmTest --tests '*FirebaseE2ETest*'
 */
class FirebaseE2ETest {
    @Test
    fun subirYLeerElRankingMundial() = runBlocking {
        if (System.getenv("CATJUMP_E2E") != "1") return@runBlocking
        dev.pgm.game.data.storage.DataStorage.delete("firebase_session")
        dev.pgm.game.data.storage.DataStorage.delete("global_best_sent")
        val repo = FirebaseGlobalScoreRepository(SystemTimeProvider())
        assertTrue(repo.isEnabled)
        assertTrue(repo.submitBest("E2E", 123), "sube la primera puntuación")
        assertFalse(repo.submitBest("E2E", 50), "una peor no se sube")
        assertTrue(repo.submitBest("E2E", 456), "una mejor sí")
        val top = repo.top(40)
        assertTrue(top.any { it.playerName == "E2E" && it.score == 456 }, "aparece en el ranking: $top")
        println("E2E OK: ${top.size} filas")
    }
}
