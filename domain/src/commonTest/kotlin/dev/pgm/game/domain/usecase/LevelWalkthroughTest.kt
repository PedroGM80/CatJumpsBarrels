package dev.pgm.game.domain.usecase

import androidx.compose.ui.unit.IntSize
import dev.pgm.game.core.utils.GameRect
import dev.pgm.game.domain.factory.ParticleFactory
import dev.pgm.game.domain.services.DefaultRandomProvider
import dev.pgm.game.input.GameInput
import dev.pgm.game.model.core.GameState
import dev.pgm.game.model.entities.Platform
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Un "bot" recorre cada escenario con la física real del juego (sin barriles):
 * sube viga a viga por las escaleras, coge el pez dorado y llega a la meta.
 * Detecta escaleras inalcanzables, peces imposibles de coger o caídas al vacío.
 */
class LevelWalkthroughTest {

    private val particles = ParticleFactory(DefaultRandomProvider())
    private val updatePlayer = UpdatePlayerUseCase(particles)
    private val checkCollisions = CheckCollisionsUseCase(particles)

    @Test
    fun cadaEscenarioSePuedeCompletarDeAbajoArriba() {
        for (level in 1..8) {
            val result = walk(level)
            assertTrue(result.reachedGoal, "Nivel $level: el bot no llegó a la meta (${result.log})")
            assertNull(result.fishLeft, "Nivel $level: el pez dorado no se pudo coger")
            assertTrue(result.ticks < 60 * 60, "Nivel $level: tardó demasiado (${result.ticks} ticks)")
            println("RECORRIDO nivel $level: ${result.ticks / 60.0}s sin barriles. ${result.log}")
        }
    }

    private data class Result(val reachedGoal: Boolean, val fishLeft: Any?, val ticks: Int, val log: String)

    private fun walk(level: Int): Result {
        var state = GameState.initial(IntSize(800, 700), level)
        val log = StringBuilder()
        var lastPlatform = -1
        repeat(60 * 90) { tick ->
            state = state.copy(time = state.time + 16)
            val input = botInput(state)
            state = updatePlayer(state, input, 1f / 60f)
            state = checkCollisions(state)
            if (state.lives < 3) fail("Nivel $level: el bot murió en el tick $tick (cayó al vacío). Recorrido: $log")

            val platform = currentPlatform(state)
            if (platform != null && platform.index != lastPlatform) {
                log.append("viga ${platform.index}@t$tick ")
                lastPlatform = platform.index
            }
            if (inWinZone(state)) return Result(true, state.powerUp, tick, log.toString())
        }
        return Result(false, state.powerUp, 60 * 90, log.toString())
    }

    /** Decide las teclas como lo haría un jugador que solo quiere subir. */
    private fun botInput(state: GameState): GameInput {
        val player = state.player
        val centerX = player.position.x + player.size / 2
        if (player.isClimbing) return GameInput(up = true)

        val platform = currentPlatform(state) ?: return GameInput()
        val fish = state.powerUp
        val targetX = when {
            // Primero el pez si está en esta viga
            fish != null && abs(fishPlatformIndex(state) - platform.index) == 0 -> fish.position.x + fish.size / 2
            platform.index == 6 -> state.winObjetive.position.x + state.winObjetive.size / 2
            else -> state.ladders
                .filter { it.bottomPlatformIndex == platform.index && !it.isBroken }
                .minByOrNull { abs(it.centerX - centerX) }
                ?.centerX ?: return GameInput()
        }
        val dx = targetX - centerX
        return when {
            dx > 2f -> GameInput(right = true)
            dx < -2f -> GameInput(left = true)
            fish != null && fishPlatformIndex(state) == platform.index -> GameInput(jump = true)
            else -> GameInput(up = true)
        }
    }

    private fun fishPlatformIndex(state: GameState): Int = state.design.powerUpPlatform

    private fun currentPlatform(state: GameState): Platform? {
        val p = state.player
        if (!p.isOnGround) return null
        val cx = p.position.x + p.size / 2
        val feet = p.position.y + p.size
        return state.platforms.filter { cx in it.left..it.right }.minByOrNull { abs(it.getYAt(cx) - feet) }
            ?.takeIf { abs(it.getYAt(cx) - feet) < 12f }
    }

    /** Misma zona de victoria que GameViewModelComplete.checkWinCondition. */
    private fun inWinZone(state: GameState): Boolean {
        val w = state.winObjetive
        return state.player.hitbox.overlaps(GameRect(w.position.x - 10f, w.position.y - 10f, w.size + 20f, w.size + 20f))
    }
}
