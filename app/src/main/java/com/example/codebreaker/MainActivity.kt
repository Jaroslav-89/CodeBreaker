package com.example.codebreaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.codebreaker.presentation.game.GameViewModel
import com.example.codebreaker.presentation.game.GameViewModelFactory
import com.example.codebreaker.presentation.navigation.CodeBreakerApp
import com.example.codebreaker.ui.theme.CodeBreakerTheme
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels {
        val koin = GlobalContext.get()
        GameViewModelFactory(
            startDailyGameUseCase = koin.get(),
            startTrainingGameUseCase = koin.get(),
            getActiveTrainingGameUseCase = koin.get(),
            getTodayDailyGameUseCase = koin.get(),
            expirePreviousDailyGameUseCase = koin.get(),
            getGameHistoryUseCase = koin.get(),
            getGameStatsUseCase = koin.get(),
            submitGuessUseCase = koin.get(),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CodeBreakerTheme {
                val state by gameViewModel.uiState.collectAsState()
                CodeBreakerApp(
                    state = state,
                    onStartDaily = gameViewModel::startDailyGame,
                    onStartTraining = gameViewModel::startTrainingGame,
                    onAddDigit = gameViewModel::addDigit,
                    onDeleteDigit = gameViewModel::removeLastDigit,
                    onSubmitGuess = gameViewModel::submitGuess,
                    onOpenStatistics = gameViewModel::openStatistics,
                    onOpenRules = gameViewModel::openRules,
                    onHome = gameViewModel::returnHome,
                )
            }
        }

        // Re-read the Moscow daily session when returning to the foreground,
        // and also at midnight if the app remains open on the home screen.
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                gameViewModel.refreshHomeForCurrentDay()
                val moscowZone = ZoneId.of("Europe/Moscow")
                while (true) {
                    val now = ZonedDateTime.now(moscowZone)
                    val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(moscowZone)
                    val millisUntilMidnight = Duration.between(now, nextMidnight)
                        .toMillis()
                        .coerceAtLeast(1L)
                    delay(millisUntilMidnight)
                    gameViewModel.refreshHomeForCurrentDay()
                }
            }
        }
    }
}
