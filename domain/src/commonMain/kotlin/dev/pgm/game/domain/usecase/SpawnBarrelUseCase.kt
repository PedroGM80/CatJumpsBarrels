package dev.pgm.game.domain.usecase

import androidx.compose.ui.geometry.Offset
import dev.pgm.game.model.core.GameConstants
import dev.pgm.game.model.core.GameState
import dev.pgm.game.model.entities.Barrel
import dev.pgm.game.model.entities.BossState

/**
 * Use Case: Generar barriles desde la posición del enemigo.
 * Responsabilidad única: Crear nuevos barriles en el juego.
 */
class SpawnBarrelUseCase {

    /** Momento (reloj de juego) a partir del cual el jefe puede lanzar el siguiente barril. */
    private var nextThrowAt = GameConstants.FIRST_BARREL_DELAY_MS
    private var barrelSpawnedInCurrentThrow = false

    operator fun invoke(state: GameState, currentTime: Long): GameState {
        val boss = state.enemy

        // Si el Boss está en IDLE, verificar si es tiempo de iniciar un nuevo lanzamiento
        if (boss.state == BossState.IDLE) {
            if (currentTime < nextThrowAt) {
                return state
            }

            // Iniciar animación de lanzamiento
            nextThrowAt = currentTime + state.design.spawnIntervalMs
            barrelSpawnedInCurrentThrow = false
            return state.copy(
                enemy = boss.copy(state = BossState.THROWING, animationFrame = 0)
            )
        }

        // Si el Boss está en THROWING, crear el barril en el momento correcto
        if (boss.state == BossState.THROWING && !barrelSpawnedInCurrentThrow) {
            // El barril se crea en el último frame de la animación de lanzamiento
            // THROWING tiene 3 frames (0, 1, 2), crear en frame 2
            if (boss.animationFrame >= 2) {
                barrelSpawnedInCurrentThrow = true

                // Velocidad del barril según el nivel actual
                val barrelSpeed = GameConstants.getBarrelSpeedForLevel(state.level)

                val newBarrel = Barrel(
                    position = Offset(
                        boss.position.x + boss.size / 2,
                        boss.position.y + boss.size
                    ),
                    currentPlatformIndex = 5,
                    velocity = Offset(barrelSpeed, 0f)
                )

                return state.copy(barrels = state.barrels + newBarrel)
            }
        }

        return state
    }

    /**
     * Reinicia el lanzador. [now] es el reloj de juego actual: el siguiente barril
     * sale un intervalo completo después, para dar margen al jugador.
     */
    fun reset(now: Long = 0L) {
        // Primer barril enseguida, sin esperar un intervalo completo
        nextThrowAt = now + GameConstants.FIRST_BARREL_DELAY_MS
        barrelSpawnedInCurrentThrow = false
    }
}
