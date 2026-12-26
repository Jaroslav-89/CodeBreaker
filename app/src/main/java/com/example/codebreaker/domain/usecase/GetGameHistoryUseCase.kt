package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.model.Guess
import com.example.codebreaker.domain.repository.GameRepository

/**
 * Loads the persisted guesses for a game session.
 *
 * Keeping this operation behind a use case means presentation never depends
 * directly on the repository or Room implementation.
 */
class GetGameHistoryUseCase(
    private val gameRepository: GameRepository,
) {
    suspend operator fun invoke(sessionId: String): List<Guess> =
        gameRepository.getGuesses(sessionId)
}
