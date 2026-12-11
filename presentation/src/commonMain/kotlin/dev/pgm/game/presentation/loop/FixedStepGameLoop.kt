package dev.pgm.game.presentation.loop

import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/** La física del juego está calibrada para 60 actualizaciones por segundo. */
const val FIXED_STEP_SECONDS: Float = 1f / 60f

/** Si llega un salto grande (pestaña en segundo plano, pausa del sistema), se recorta. */
private const val MAX_FRAME_SECONDS = 0.25f

/** Evita la "espiral de la muerte" si un frame tarda mucho. */
private const val MAX_STEPS_PER_FRAME = 5

/**
 * Bucle de juego sincronizado con el refresco de pantalla y con paso fijo.
 *
 * - Usa [withFrameNanos], que en web va con requestAnimationFrame y en escritorio
 *   con el vsync de Compose: sin tirones como con `delay(16)`.
 * - Llama a [step] un número entero de veces a 60 Hz, de modo que el juego
 *   va a la misma velocidad en pantallas de 60, 120 o 144 Hz.
 *
 * Debe llamarse desde un `LaunchedEffect`.
 */
suspend fun runFixedStepGameLoop(step: (deltaSeconds: Float) -> Unit) {
    var lastFrameNanos = -1L
    var accumulator = 0f
    while (currentCoroutineContext().isActive) {
        withFrameNanos { frameNanos ->
            if (lastFrameNanos < 0) lastFrameNanos = frameNanos
            accumulator += ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceAtMost(MAX_FRAME_SECONDS)
            lastFrameNanos = frameNanos
            var steps = 0
            while (accumulator >= FIXED_STEP_SECONDS && steps < MAX_STEPS_PER_FRAME) {
                step(FIXED_STEP_SECONDS)
                accumulator -= FIXED_STEP_SECONDS
                steps++
            }
            if (steps == MAX_STEPS_PER_FRAME) accumulator = 0f
        }
    }
}
