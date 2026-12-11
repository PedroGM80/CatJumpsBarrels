package dev.pgm.game.model.core

import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LevelDesignTest {

    @Test
    fun losNivelesSeRepitenCadaCuatroConMasRitmo() {
        val nivel1 = LevelDesigns.forLevel(1)
        val nivel5 = LevelDesigns.forLevel(5)
        assertEquals(nivel1.name, nivel5.name)
        assertTrue(nivel5.spawnIntervalMs < nivel1.spawnIntervalMs)
    }

    @Test
    fun elIntervaloDeBarrilesNuncaBajaDelMinimo() {
        assertTrue(LevelDesigns.forLevel(200).spawnIntervalMs >= 1000L)
    }

    @Test
    fun cadaNivelTieneSuPezDoradoYSuNumero() {
        for (level in 1..8) {
            val state = GameState.initial(IntSize(800, 700), level)
            assertEquals(level, state.level)
            val fish = assertNotNull(state.powerUp)
            assertTrue(fish.position.x in 0f..GameConstants.LEVEL_WIDTH, "pez fuera del nivel en el nivel $level")
        }
    }

    @Test
    fun lasEscalerasIntermediasCambianSegunElNivel() {
        val escaleras1 = GameState.initial(IntSize(800, 700), 1).ladders.map { it.position.x }
        val escaleras2 = GameState.initial(IntSize(800, 700), 2).ladders.map { it.position.x }
        assertEquals(escaleras1.size, escaleras2.size)
        assertNotEquals(escaleras1, escaleras2)
    }

    @Test
    fun todasLasEscalerasTienenAlturaPositiva() {
        for (level in 1..4) {
            GameState.initial(IntSize(800, 700), level).ladders.forEach {
                assertTrue(it.height > 0f, "escalera sin altura en el nivel $level")
            }
        }
    }

    @Test
    fun soloElNivel1TieneLasEscalerasIntermediasAbiertas() {
        assertTrue(!LevelDesigns.forLevel(1).brokenMiddleLadders)
        for (level in 2..12) assertTrue(LevelDesigns.forLevel(level).brokenMiddleLadders, "nivel $level")
    }
}
