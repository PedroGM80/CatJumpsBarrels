package dev.pgm.game.presentation.demo

import dev.pgm.game.input.GameInput
import dev.pgm.game.model.core.GameState
import dev.pgm.game.model.entities.Platform
import dev.pgm.game.model.entities.PlayerState
import kotlin.math.abs
import kotlin.random.Random

/** Bot sencillo: sube por la escalera más cercana, coge el pez y salta los barriles que se acercan. */
class DemoBot(private val random: Random = Random.Default) {
    fun input(s: GameState): GameInput {
        val p = s.player
        if (p.state == PlayerState.DEAD) return GameInput()
        if (p.isClimbing) return GameInput(up = true)
        val platform = currentPlatform(s) ?: return GameInput()
        val cx = p.position.x + p.size / 2
        val feet = p.position.y + p.size

        // Saltar barriles que vienen rodando por la misma viga
        val danger = s.barrels.any { b ->
            val bx = b.position.x + b.size / 2
            val dy = abs((b.position.y + b.size) - feet)
            dy < 20f && abs(bx - cx) < 55f && ((b.velocity.x > 0 && bx < cx) || (b.velocity.x < 0 && bx > cx))
        }
        if (danger && !s.isPowered) return GameInput(jump = true)

        val fish = s.powerUp
        val targetX = when {
            fish != null && s.design.powerUpPlatform == platform.index -> fish.position.x + fish.size / 2
            platform.index == 6 -> s.winObjetive.position.x + s.winObjetive.size / 2
            else -> s.ladders.filter { it.bottomPlatformIndex == platform.index && !it.isBroken }
                .minByOrNull { abs(it.centerX - cx) }?.centerX ?: return GameInput()
        }
        val dx = targetX - cx
        return when {
            dx > 2f -> GameInput(right = true)
            dx < -2f -> GameInput(left = true)
            fish != null && s.design.powerUpPlatform == platform.index -> GameInput(jump = random.nextBoolean())
            else -> GameInput(up = true)
        }
    }

    private fun currentPlatform(s: GameState): Platform? {
        val p = s.player
        if (!p.isOnGround) return null
        val cx = p.position.x + p.size / 2
        val feet = p.position.y + p.size
        return s.platforms.filter { cx in it.left..it.right }.minByOrNull { abs(it.getYAt(cx) - feet) }
            ?.takeIf { abs(it.getYAt(cx) - feet) < 12f }
    }
}
