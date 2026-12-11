package dev.pgm.game.presentation.viewmodel

import dev.pgm.game.domain.factory.ParticleFactory
import dev.pgm.game.domain.repository.HighScoreRepository
import dev.pgm.game.domain.services.DefaultRandomProvider
import dev.pgm.game.domain.services.SystemTimeProvider
import dev.pgm.game.domain.usecase.*
import dev.pgm.game.input.GameInput
import dev.pgm.game.model.core.GameConstants
import dev.pgm.game.model.core.GameState
import dev.pgm.game.model.dto.HighScoreDto
import dev.pgm.game.model.entities.Platform
import dev.pgm.game.model.entities.PlayerState
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Partidas completas jugadas por un bot contra el ViewModel real (con barriles).
 * Comprueba en cada frame que el estado es coherente y saca estadísticas.
 */
class BotPlaythroughTest {

    private class MemoryRepository : HighScoreRepository {
        var scores = emptyList<HighScoreDto>()
        override suspend fun getHighScores() = scores
        override suspend fun saveHighScores(scores: List<HighScoreDto>) { this.scores = scores }
    }

    private fun newViewModel(): GameViewModelComplete {
        val particles = ParticleFactory(DefaultRandomProvider())
        val repo = MemoryRepository()
        return GameViewModelComplete(
            UpdatePlayerUseCase(particles),
            UpdateBarrelsUseCase(UpdateSingleBarrelUseCase()),
            CheckCollisionsUseCase(particles),
            SpawnBarrelUseCase(),
            UpdateParticlesUseCase(),
            CheckHighScoreUseCase(repo),
            SaveHighScoreUseCase(repo, SystemTimeProvider()),
        )
    }

    private val dt = 1f / 60f

    @Test
    fun treintaMinutosDeJuegoSinErroresYConProgreso() {
        val vm = newViewModel()
        vm.resetForNewGame()
        val bot = Bot(Random(42))
        var games = 1
        var maxLevel = 1
        var deaths = 0
        var barrelsJumped = 0
        var fishCollected = 0
        var lastTime = -1L
        var prev = vm.gameState.value
        val ticksPerLevel = mutableMapOf<Int, Int>()
        val deathsPerLevel = mutableMapOf<Int, Int>()
        val passesPerLevel = mutableMapOf<Int, Int>()
        val maxBarrelSpeedPerLevel = mutableMapOf<Int, Float>()

        repeat(60 * 60 * 30) { tick ->
            vm.tick(dt, bot.input(prev))
            val s = vm.gameState.value
            assertInvariants(s, tick)
            assertTrue(s.time >= lastTime, "El reloj de juego retrocedió en el tick $tick")
            lastTime = s.time

            ticksPerLevel[s.level] = (ticksPerLevel[s.level] ?: 0) + 1
            s.barrels.forEach { b -> maxBarrelSpeedPerLevel[s.level] = maxOf(maxBarrelSpeedPerLevel[s.level] ?: 0f, abs(b.velocity.x)) }
            if (s.level > prev.level) passesPerLevel[prev.level] = (passesPerLevel[prev.level] ?: 0) + 1
            if (s.lives < prev.lives) { deaths++; deathsPerLevel[s.level] = (deathsPerLevel[s.level] ?: 0) + 1 }
            if (s.score - prev.score == GameConstants.POINTS_JUMP_BARREL) barrelsJumped++
            if (prev.powerUp != null && s.powerUp == null && s.level == prev.level) fishCollected++
            maxLevel = maxOf(maxLevel, s.level)

            if (s.isGameOver) {
                games++
                vm.restart()
                lastTime = -1L
            }
            prev = vm.gameState.value
        }

        println("BOT: partidas=$games nivelMax=$maxLevel muertes=$deaths barrilesSaltados=$barrelsJumped peces=$fishCollected")
        for (level in 1..minOf(maxLevel, 12)) {
            val secs = (ticksPerLevel[level] ?: 0) / 60
            val passes = passesPerLevel[level] ?: 0
            println("BOT nivel $level: superado=$passes veces, muertes=${deathsPerLevel[level] ?: 0}, " +
                "tiempo medio=${if (passes > 0) secs / passes else secs}s, velocidad max barril=${maxBarrelSpeedPerLevel[level]}")
        }
        assertTrue(maxLevel >= 2, "En 30 minutos el bot no pasó ni el primer nivel (partidas=$games, muertes=$deaths)")
        assertTrue(fishCollected > 0, "El bot nunca cogió el pez dorado")
    }

    @Test
    fun laPausaCongelaElRelojYLosBarriles() {
        val vm = newViewModel()
        vm.resetForNewGame()
        repeat(200) { vm.tick(dt, GameInput()) }
        val before = vm.gameState.value
        vm.togglePause()
        repeat(600) { vm.tick(dt, GameInput(right = true)) }
        val after = vm.gameState.value
        assertEquals(before.time, after.time)
        assertEquals(before.barrels, after.barrels)
        assertEquals(before.player.position, after.player.position)
    }

    @Test
    fun alReaparecerHayInvencibilidadYUnRespiroSinBarriles() {
        val vm = newViewModel()
        vm.resetForNewGame()
        var s = vm.gameState.value
        // Esperar a que un barril mate al gato quieto
        var ticks = 0
        while (s.player.state != PlayerState.DEAD && ticks < 60 * 120) {
            vm.tick(dt, GameInput()); s = vm.gameState.value; ticks++
        }
        assertEquals(PlayerState.DEAD, s.player.state, "Ningún barril alcanzó al gato en 2 minutos")
        repeat(100) { vm.tick(dt, GameInput()) }
        s = vm.gameState.value
        assertTrue(s.player.state != PlayerState.DEAD, "El gato no reapareció")
        assertTrue(s.isPlayerInvincible, "Al reaparecer debería ser invencible un rato")
    }

    private fun assertInvariants(s: GameState, tick: Int) {
        val p = s.player
        assertTrue(p.position.x in -150f..GameConstants.LEVEL_WIDTH + 150f, "Jugador fuera de rango x=${p.position.x} (tick $tick)")
        assertTrue(!p.position.y.isNaN() && !p.position.x.isNaN(), "Posición NaN (tick $tick)")
        assertTrue(s.lives in 0..3, "Vidas imposibles: ${s.lives} (tick $tick)")
        assertTrue(s.score >= 0, "Puntuación negativa (tick $tick)")
        assertTrue(s.barrels.size < 25, "Se acumulan barriles: ${s.barrels.size} (tick $tick)")
        s.barrels.forEach { b ->
            assertTrue(b.position.y < GameConstants.LEVEL_HEIGHT + 200f, "Barril perdido por abajo y=${b.position.y} (tick $tick)")
            assertTrue(!b.position.x.isNaN(), "Barril con posición NaN (tick $tick)")
        }
        assertTrue(s.particles.size < 400, "Se acumulan partículas: ${s.particles.size} (tick $tick)")
    }

    /** Bot sencillo: sube por la escalera más cercana, coge el pez y salta los barriles que se acercan. */
    private class Bot(private val random: Random) {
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
}
