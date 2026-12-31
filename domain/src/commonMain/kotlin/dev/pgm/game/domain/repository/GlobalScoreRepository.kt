package dev.pgm.game.domain.repository

import dev.pgm.game.model.dto.HighScoreDto

/**
 * Ranking mundial (online). Si no hay configuración o red, todo falla en silencio:
 * el juego sigue con el ranking local de siempre.
 */
interface GlobalScoreRepository {
    /** false si el juego no tiene backend configurado: la pantalla no enseña el ranking mundial. */
    val isEnabled: Boolean

    /** Sube la mejor puntuación del jugador si supera la ya enviada. true si se guardó. */
    suspend fun submitBest(playerName: String, score: Int): Boolean

    /** Los mejores del mundo, de más a menos. Lista vacía sin red. */
    suspend fun top(limit: Int): List<HighScoreDto>
}
