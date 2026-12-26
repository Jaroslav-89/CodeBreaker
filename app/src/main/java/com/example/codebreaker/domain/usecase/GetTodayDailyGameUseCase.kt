package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate

/**
 * Returns today's persisted daily session without creating a new challenge.
 *
 * The challenge date follows the same Europe/Moscow boundary as
 * StartDailyGameUseCase so the home card always reflects the actual daily game.
 */
class GetTodayDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend operator fun invoke(): GameSession? {
        val today = LocalDate.ofInstant(
            clock.instant(),
            StartDailyGameUseCase.DAILY_TIME_ZONE,
        )
        return gameRepository.getDailySession(today)
    }
}
