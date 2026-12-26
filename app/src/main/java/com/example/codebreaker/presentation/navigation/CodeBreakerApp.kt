package com.example.codebreaker.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.presentation.game.GameRoute
import com.example.codebreaker.presentation.game.GameScreen
import com.example.codebreaker.presentation.game.GameUiState
import com.example.codebreaker.presentation.home.HomeScreen
import com.example.codebreaker.presentation.result.ResultScreen

@Composable
fun CodeBreakerApp(
    state: GameUiState,
    onStartDaily: () -> Unit,
    onStartTraining: () -> Unit,
    onAddDigit: (Char) -> Unit,
    onDeleteDigit: () -> Unit,
    onSubmitGuess: () -> Unit,
    onHome: () -> Unit,
) {
    BackHandler(enabled = state.route != GameRoute.HOME, onBack = onHome)

    when (state.route) {
        GameRoute.HOME -> HomeScreen(
            state = state,
            onStartDaily = onStartDaily,
            onStartTraining = onStartTraining,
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
                    onNewTraining = onStartTraining,
                    onHome = onHome,
                )
            } else {
                HomeScreen(
                    state = state,
                    onStartDaily = onStartDaily,
                    onStartTraining = onStartTraining,
                )
            }
        }
    }
}
