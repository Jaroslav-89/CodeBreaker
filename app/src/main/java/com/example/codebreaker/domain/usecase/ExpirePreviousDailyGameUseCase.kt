package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate

/**
 * Expires any unfinished daily sessions older than the current Moscow date.
 *
 * Returns the Moscow calendar date used for the expiration transaction.
 */
class ExpirePreviousDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend operator fun invoke(): LocalDate {
        val now = clock.instant()
        val currentDate = now.atZone(StartDailyGameUseCase.DAILY_TIME_ZONE).toLocalDate()
        gameRepository.expirePreviousDailySessions(
            currentDate = currentDate,
            expiredAtEpochMs = now.toEpochMilli(),
        )
        return currentDate
    }
}
