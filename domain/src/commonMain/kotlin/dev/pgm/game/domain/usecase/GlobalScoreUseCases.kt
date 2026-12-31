package dev.pgm.game.domain.usecase

import dev.pgm.game.domain.repository.GlobalScoreRepository
import dev.pgm.game.model.dto.HighScoreDto

/** Sube la puntuación al ranking mundial (sin bloquear el juego: el que llama lo lanza aparte). */
class SubmitGlobalScoreUseCase(
    private val globalScoreRepository: GlobalScoreRepository
) {
    suspend operator fun invoke(playerName: String, score: Int): Boolean =
        if (!globalScoreRepository.isEnabled || score <= 0 || playerName.isBlank()) false
        else globalScoreRepository.submitBest(playerName, score)
}

/** Los mejores del mundo. */
class GetGlobalTopScoresUseCase(
    private val globalScoreRepository: GlobalScoreRepository
) {
    val isEnabled: Boolean get() = globalScoreRepository.isEnabled

    suspend operator fun invoke(limit: Int = 40): List<HighScoreDto> =
        if (!globalScoreRepository.isEnabled) emptyList() else globalScoreRepository.top(limit)
}
