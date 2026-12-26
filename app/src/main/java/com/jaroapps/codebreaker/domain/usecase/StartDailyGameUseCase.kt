package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.engine.DailyCodeGenerator
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

class StartDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val dailyCodeGenerator: DailyCodeGenerator,
    private val clock: Clock = Clock.systemUTC(),
    private val zoneIdProvider: () -> ZoneId = { ZoneId.systemDefault() },
) {
    /** Starts or resumes today's shared daily game using the device's local date. */
    suspend operator fun invoke(): GameSession {
        val now = clock.instant()
        val date = now.atZone(zoneIdProvider()).toLocalDate()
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
}
