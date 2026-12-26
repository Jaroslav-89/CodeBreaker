package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.repository.GameRepository

/**
 * Restores the single active training session, if one exists.
 */
class GetActiveTrainingGameUseCase(
    private val gameRepository: GameRepository,
) {
    suspend operator fun invoke(): GameSession? =
        gameRepository.getActiveTrainingSession()
}
