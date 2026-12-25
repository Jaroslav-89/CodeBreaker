package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.engine.DailyCodeGenerator
import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.repository.GameRepository
import java.time.LocalDate

class StartDailyGameUseCase(
    private val gameRepository: GameRepository,
    private val dailyCodeGenerator: DailyCodeGenerator
) {
    suspend operator fun invoke(date: LocalDate, startedAtEpochMs: Long): GameSession {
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
            startedAtEpochMs = startedAtEpochMs
        )
        return gameRepository.createDailySession(candidate)
    }
}
