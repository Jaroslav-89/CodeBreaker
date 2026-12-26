package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/**
 * Expires unfinished daily sessions older than the device's current local date.
 * Returns the local calendar date used for the expiration transaction.
 */
class ExpirePreviousDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val zoneIdProvider: () -> ZoneId = { ZoneId.systemDefault() },
) {
    suspend operator fun invoke(): LocalDate {
        val now = clock.instant()
        val currentDate = now.atZone(zoneIdProvider()).toLocalDate()
        gameRepository.expirePreviousDailySessions(
            currentDate = currentDate,
            expiredAtEpochMs = now.toEpochMilli(),
        )
        return currentDate
    }
}
