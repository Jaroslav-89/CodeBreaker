package com.jaroapps.codebreaker.presentation.game

import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStats
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess

enum class GameRoute {
    HOME,
    GAME,
    RESULT,
    STATISTICS,
    RULES,
}

data class GameUiState(
    val route: GameRoute = GameRoute.HOME,
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val hasActiveTraining: Boolean = false,
    val dailySession: GameSession? = null,
    val session: GameSession? = null,
    val guesses: List<Guess> = emptyList(),
    val currentInput: String = "",
    val stats: GameStats = emptyGameStats(),
    val dailyStats: GameStats = emptyGameStats(),
    val trainingStats: GameStats = emptyGameStats(),
    val errorMessage: String? = null,
) {
    val remainingAttempts: Int
        get() = (GameSession.MAX_ATTEMPTS - (session?.attemptsCount ?: 0)).coerceAtLeast(0)

    val dailyActionLabel: String
        get() = when (dailySession?.status) {
            null -> "НАЧАТЬ ИСПЫТАНИЕ"
            GameStatus.IN_PROGRESS -> "ПРОДОЛЖИТЬ"
            GameStatus.WON, GameStatus.LOST, GameStatus.EXPIRED -> "ВЫПОЛНЕНО"
        }

    val dailyDescription: String
        get() = when (dailySession?.status) {
            null -> "Одна общая комбинация на сегодня. У тебя 10 попыток, чтобы взломать её."
            GameStatus.IN_PROGRESS ->
                "Ты уже начал сегодняшнее испытание. Осталось попыток: " +
                    (GameSession.MAX_ATTEMPTS - (dailySession?.attemptsCount ?: 0)).coerceAtLeast(0) + "."
            GameStatus.WON -> "Код дня разгадан! Новое испытание станет доступно завтра."
            GameStatus.LOST -> "Попытки закончились. Новое испытание станет доступно завтра."
            GameStatus.EXPIRED -> "Время этого ежедневного задания истекло."
        }

    val canOpenDaily: Boolean
        get() = dailySession?.status == null || dailySession?.status == GameStatus.IN_PROGRESS

    val canSubmit: Boolean
        get() = route == GameRoute.GAME &&
            session?.status == GameStatus.IN_PROGRESS &&
            currentInput.length == 4 &&
            !isBusy
}

private fun emptyGameStats() = GameStats(
    completedGames = 0,
    wins = 0,
    losses = 0,
    winRatePercent = 0.0,
    averageAttemptsToWin = null,
    bestAttemptsToWin = null,
)
