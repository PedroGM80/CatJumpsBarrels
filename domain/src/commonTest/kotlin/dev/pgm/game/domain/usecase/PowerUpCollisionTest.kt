package dev.pgm.game.domain.usecase

import androidx.compose.ui.unit.IntSize
import dev.pgm.game.domain.factory.ParticleFactory
import dev.pgm.game.domain.services.DefaultRandomProvider
import dev.pgm.game.model.core.GameConstants
import dev.pgm.game.model.core.GameState
import dev.pgm.game.model.entities.Barrel
import dev.pgm.game.model.entities.PlayerState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PowerUpCollisionTest {

    private val now = 10_000L
    private val checkCollisions = CheckCollisionsUseCase(ParticleFactory(DefaultRandomProvider()))

    private fun stateWithPlayerOnFish(): GameState {
        val state = GameState.initial(IntSize(800, 700), 1).copy(time = now)
        val fish = state.powerUp!!
        return state.copy(player = state.player.copy(position = fish.position))
    }

    @Test
    fun cogerElPezDaPuntosYActivaElPoder() {
        val result = checkCollisions(stateWithPlayerOnFish())
        assertNull(result.powerUp)
        assertEquals(GameConstants.POINTS_POWER_UP, result.score)
        assertEquals(now + GameConstants.POWER_UP_DURATION_MS, result.poweredUntil)
    }

    @Test
    fun conElPoderActivoUnBarrilSeRompeEnVezDeMatar() {
        val base = GameState.initial(IntSize(800, 700), 1).copy(time = now)
        val barrel = Barrel(position = base.player.position)
        val powered = base.copy(
            powerUp = null,
            poweredUntil = now + 5_000,
            barrels = listOf(barrel),
        )
        val result = checkCollisions(powered)
        assertTrue(result.barrels.isEmpty())
        assertEquals(GameConstants.POINTS_SMASH_BARREL, result.score)
        assertNotEquals(PlayerState.DEAD, result.player.state)
        assertEquals(3, result.lives)
    }

    @Test
    fun sinPoderElBarrilQuitaUnaVida() {
        val base = GameState.initial(IntSize(800, 700), 1).copy(time = now)
        val state = base.copy(powerUp = null, barrels = listOf(Barrel(position = base.player.position)))
        val result = checkCollisions(state)
        assertEquals(2, result.lives)
        assertEquals(PlayerState.DEAD, result.player.state)
        assertEquals(now, result.playerDeathTimestamp)
    }

    @Test
    fun elPoderSeAcabaSegunElRelojDeJuegoNoElReal() {
        val state = GameState.initial(IntSize(800, 700), 1).copy(time = now, poweredUntil = now + 100)
        assertTrue(state.isPowered)
        assertTrue(!state.copy(time = now + 100).isPowered)
    }
}
