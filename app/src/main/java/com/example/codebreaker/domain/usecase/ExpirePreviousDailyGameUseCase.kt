package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.repository.GameRepository
import java.time.LocalDate

class ExpirePreviousDailyGameUseCase(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(currentDate: LocalDate, expiredAtEpochMs: Long): Int =
        gameRepository.expirePreviousDailySessions(currentDate, expiredAtEpochMs)
}
