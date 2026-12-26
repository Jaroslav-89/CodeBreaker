package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.engine.TrainingCodeGenerator
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.util.UUID

class StartTrainingGameUseCase(
    private val gameRepository: GameRepository,
    private val trainingCodeGenerator: TrainingCodeGenerator,
    private val clock: Clock = Clock.systemUTC(),
) {
    /** Starts a new training session or resumes the currently active one. */
    suspend operator fun invoke(): GameSession =
        invoke(startedAtEpochMs = clock.millis())

    /** Explicit timestamp overload for deterministic tests. */
    suspend operator fun invoke(startedAtEpochMs: Long): GameSession {
        gameRepository.getActiveTrainingSession()?.let { return it }

        val candidate = GameSession(
            id = UUID.randomUUID().toString(),
            mode = GameMode.TRAINING,
            challengeDate = null,
            generatorVersion = 0,
            secretCode = trainingCodeGenerator.generate(),
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 0,
            startedAtEpochMs = startedAtEpochMs,
        )
        return gameRepository.createTrainingSession(candidate)
    }
}
