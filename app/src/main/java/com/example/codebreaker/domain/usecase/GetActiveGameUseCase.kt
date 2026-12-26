package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.repository.GameRepository

class GetActiveGameUseCase(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(sessionId: String): GameSession? =
        gameRepository.getSession(sessionId)
}
