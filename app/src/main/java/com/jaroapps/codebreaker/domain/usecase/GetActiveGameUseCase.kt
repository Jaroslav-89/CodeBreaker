package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.repository.GameRepository

class GetActiveGameUseCase(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(sessionId: String): GameSession? =
        gameRepository.getSession(sessionId)
}
