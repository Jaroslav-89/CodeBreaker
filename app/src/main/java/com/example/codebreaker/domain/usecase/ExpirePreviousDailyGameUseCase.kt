package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate

/**
 * Expires any unfinished daily sessions older than the current Moscow date.
 */
class ExpirePreviousDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend operator fun invoke(): Int {
        val now = clock.instant()
        val currentDate = LocalDate.ofInstant(now, StartDailyGameUseCase.DAILY_TIME_ZONE)
        return gameRepository.expirePreviousDailySessions(
            currentDate = currentDate,
            expiredAtEpochMs = now.toEpochMilli(),
        )
    }
}
