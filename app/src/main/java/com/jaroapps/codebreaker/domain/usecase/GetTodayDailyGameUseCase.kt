package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/**
 * Returns today's persisted daily session without creating a new record.
 * The date uses the current device time zone at the moment of this call.
 */
class GetTodayDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val zoneIdProvider: () -> ZoneId = { ZoneId.systemDefault() },
) {
    suspend operator fun invoke(): GameSession? {
        val today = clock.instant()
            .atZone(zoneIdProvider())
            .toLocalDate()
        return gameRepository.getDailySession(today)
    }
}
