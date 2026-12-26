package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.repository.GameRepository

/**
 * Restores the single active training session, if one exists.
 */
class GetActiveTrainingGameUseCase(
    private val gameRepository: GameRepository,
) {
    suspend operator fun invoke(): GameSession? =
        gameRepository.getActiveTrainingSession()
}
