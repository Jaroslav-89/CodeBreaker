package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameStats
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.repository.GameRepository

class GetGameStatsUseCase(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(mode: GameMode? = null): GameStats {
        val completed = gameRepository.getCompletedSessions(mode)
        val wins = completed.filter { it.status == GameStatus.WON }
        val losses = completed.filter { it.status == GameStatus.LOST }
        val winningAttempts = wins.map { it.attemptsCount }

        return GameStats(
            completedGames = completed.size,
            wins = wins.size,
            losses = losses.size,
            winRatePercent = if (completed.isEmpty()) 0.0 else wins.size * 100.0 / completed.size,
            averageAttemptsToWin = winningAttempts.takeIf { it.isNotEmpty() }?.average(),
            bestAttemptsToWin = winningAttempts.minOrNull()
        )
    }
}
