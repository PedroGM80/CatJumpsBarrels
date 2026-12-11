package dev.pgm.game.model.entities

import androidx.compose.ui.geometry.Offset
import dev.pgm.game.core.utils.GameRect

/**
 * Pez dorado: al cogerlo, el gato rompe los barriles que toca durante unos segundos.
 */
data class PowerUp(
    val position: Offset,
    val size: Float = SIZE,
) {
    val hitbox: GameRect get() = GameRect(position.x, position.y, size, size)

    companion object {
        const val SIZE = 26f
    }
}
