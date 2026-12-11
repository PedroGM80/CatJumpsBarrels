package dev.pgm.game.model.utils

import androidx.compose.ui.geometry.Offset

data class ScorePopup(
    val position: Offset,
    val points: Int,
    /** Instante de creación en el reloj de juego (GameState.time). */
    val createdAt: Long
)
