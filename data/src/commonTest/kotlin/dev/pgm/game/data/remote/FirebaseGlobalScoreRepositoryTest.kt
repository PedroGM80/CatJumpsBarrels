package dev.pgm.game.data.remote

import dev.pgm.game.domain.services.TimeProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FirebaseGlobalScoreRepositoryTest {

    private val clock = object : TimeProvider {
        override fun currentTimeMillis(): Long = 0L
    }

    @Test
    fun fechasEnUtc() {
        assertEquals("1970-01-01T00:00:00Z", FirebaseGlobalScoreRepository.isoUtc(0L))
        assertEquals("2026-12-30T21:30:05Z", FirebaseGlobalScoreRepository.isoUtc(1_798_666_205_000L))
        assertEquals("2024-02-29T00:00:00Z", FirebaseGlobalScoreRepository.isoUtc(1_709_164_800_000L))
    }

    @Test
    fun nombreLimpio() {
        assertEquals("PEDRO", FirebaseGlobalScoreRepository.cleanName("  pedro!! "))
        assertEquals("PLAYER", FirebaseGlobalScoreRepository.cleanName("???"))
        assertEquals(12, FirebaseGlobalScoreRepository.cleanName("abcdefghijklmnopq").length)
    }

    @Test
    fun sinConfiguracionQuedaApagado() {
        assertFalse(FirebaseGlobalScoreRepository(clock, apiKey = "", projectId = "").isEnabled)
    }
}
