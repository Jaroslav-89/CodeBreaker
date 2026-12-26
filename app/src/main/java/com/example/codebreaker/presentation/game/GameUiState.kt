package com.example.codebreaker.presentation.game

import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStats
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.model.Guess

enum class GameRoute {
    HOME,
    GAME,
    RESULT,
}

data class GameUiState(
    val route: GameRoute = GameRoute.HOME,
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val hasActiveTraining: Boolean = false,
    val session: GameSession? = null,
    val guesses: List<Guess> = emptyList(),
    val currentInput: String = "",
    val stats: GameStats = GameStats(
        completedGames = 0,
        wins = 0,
        losses = 0,
        winRatePercent = 0.0,
        averageAttemptsToWin = null,
        bestAttemptsToWin = null,
    ),
    val errorMessage: String? = null,
) {
    val remainingAttempts: Int
        get() = (GameSession.MAX_ATTEMPTS - (session?.attemptsCount ?: 0)).coerceAtLeast(0)

    val canSubmit: Boolean
        get() = route == GameRoute.GAME &&
            session?.status == GameStatus.IN_PROGRESS &&
            currentInput.length == 4 &&
            !isBusy
}
