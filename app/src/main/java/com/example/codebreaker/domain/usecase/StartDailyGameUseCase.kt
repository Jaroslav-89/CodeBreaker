package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.engine.DailyCodeGenerator
import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

class StartDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val dailyCodeGenerator: DailyCodeGenerator,
    private val clock: Clock = Clock.systemUTC(),
) {
    /** Starts or resumes today's shared daily game using Europe/Moscow. */
    suspend operator fun invoke(): GameSession {
        val now = clock.instant()
        val date = now.atZone(DAILY_TIME_ZONE).toLocalDate()
        return invoke(date = date, startedAtEpochMs = now.toEpochMilli())
    }

    /** Explicit date/time overload for deterministic tests. */
    suspend operator fun invoke(
        date: LocalDate,
        startedAtEpochMs: Long,
    ): GameSession {
        gameRepository.expirePreviousDailySessions(date, startedAtEpochMs)
        gameRepository.getDailySession(date)?.let { return it }

        val version = DailyCodeGenerator.CURRENT_VERSION
        val candidate = GameSession(
            id = "daily:$date",
            mode = GameMode.DAILY,
            challengeDate = date,
            generatorVersion = version,
            secretCode = dailyCodeGenerator.generate(date, version),
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 0,
            startedAtEpochMs = startedAtEpochMs,
        )
        return gameRepository.createDailySession(candidate)
    }

    companion object {
        val DAILY_TIME_ZONE: ZoneId = ZoneId.of("Europe/Moscow")
    }
}
