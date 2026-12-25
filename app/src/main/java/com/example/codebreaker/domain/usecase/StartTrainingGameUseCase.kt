package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.engine.TrainingCodeGenerator
import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.repository.GameRepository
import java.util.UUID

class StartTrainingGameUseCase(
    private val gameRepository: GameRepository,
    private val trainingCodeGenerator: TrainingCodeGenerator
) {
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
            startedAtEpochMs = startedAtEpochMs
        )
        return gameRepository.createTrainingSession(candidate)
    }
}
