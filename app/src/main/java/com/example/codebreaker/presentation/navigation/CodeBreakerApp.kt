package com.example.codebreaker.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.presentation.game.GameRoute
import com.example.codebreaker.presentation.game.GameScreen
import com.example.codebreaker.presentation.game.GameUiState
import com.example.codebreaker.presentation.home.HomeScreen
import com.example.codebreaker.presentation.result.ResultScreen
import com.example.codebreaker.presentation.rules.RulesScreen
import com.example.codebreaker.presentation.statistics.StatisticsScreen

@Composable
fun CodeBreakerApp(
    state: GameUiState,
    onStartDaily: () -> Unit,
    onStartTraining: () -> Unit,
    onAddDigit: (Char) -> Unit,
    onDeleteDigit: () -> Unit,
    onSubmitGuess: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenRules: () -> Unit,
    onHome: () -> Unit,
) {
    // Keep consuming system Back while a persistence operation is pending.
    // Leaving the game before its write completes could otherwise discard
    // the in-flight state and let its result overwrite a subsequent screen.
    BackHandler(enabled = state.route != GameRoute.HOME) {
        if (!state.isBusy) onHome()
    }

    when (state.route) {
        GameRoute.HOME -> HomeScreen(
            state = state,
            onStartDaily = onStartDaily,
            onStartTraining = onStartTraining,
            onOpenStatistics = onOpenStatistics,
            onOpenRules = onOpenRules,
        )

        GameRoute.GAME -> GameScreen(
            state = state,
            onAddDigit = onAddDigit,
            onDelete = onDeleteDigit,
            onSubmit = onSubmitGuess,
            onHome = onHome,
        )

        GameRoute.RESULT -> {
            val session: GameSession? = state.session
            if (session != null) {
                ResultScreen(
                    session = session,
                    guesses = state.guesses,
                    errorMessage = state.errorMessage,
                    onNewTraining = onStartTraining,
                    onHome = onHome,
                )
            } else {
                HomeScreen(
                    state = state,
                    onStartDaily = onStartDaily,
                    onStartTraining = onStartTraining,
                    onOpenStatistics = onOpenStatistics,
                    onOpenRules = onOpenRules,
                )
            }
        }

        GameRoute.STATISTICS -> StatisticsScreen(
            overall = state.stats,
            daily = state.dailyStats,
            training = state.trainingStats,
            onBack = onHome,
        )

        GameRoute.RULES -> RulesScreen(onBack = onHome)
    }
}
