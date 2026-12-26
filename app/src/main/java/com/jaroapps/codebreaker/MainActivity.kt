package com.jaroapps.codebreaker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jaroapps.codebreaker.presentation.game.GameRoute
import com.jaroapps.codebreaker.presentation.game.GameViewModel
import com.jaroapps.codebreaker.presentation.game.GameViewModelFactory
import com.jaroapps.codebreaker.presentation.navigation.CodeBreakerApp
import com.jaroapps.codebreaker.ui.theme.CodeBreakerTheme
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

internal fun requiresLandscapeOrientation(route: GameRoute): Boolean =
    route == GameRoute.GAME

class MainActivity : ComponentActivity() {

    private val localTimeChangeEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val localTimeChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            localTimeChangeEvents.tryEmit(Unit)
        }
    }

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
                val targetOrientation = if (requiresLandscapeOrientation(state.route)) {
                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }

                SideEffect {
                    if (requestedOrientation != targetOrientation) {
                        requestedOrientation = targetOrientation
                    }
                }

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

        // Re-read the local daily session on resume and at the device's next
        // local midnight. A time/date/time-zone broadcast restarts this timer.
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                localTimeChangeEvents
                    .onStart { emit(Unit) }
                    .collectLatest {
                        while (true) {
                            gameViewModel.refreshHomeForCurrentDay()
                            val deviceZone = ZoneId.systemDefault()
                            val now = ZonedDateTime.now(deviceZone)
                            val nextMidnight = now.toLocalDate()
                                .plusDays(1)
                                .atStartOfDay(deviceZone)
                            val millisUntilMidnight = Duration.between(now, nextMidnight)
                                .toMillis()
                                .coerceAtLeast(1L)
                            delay(millisUntilMidnight)
                        }
                    }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            localTimeChangeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
    }

    override fun onStop() {
        unregisterReceiver(localTimeChangeReceiver)
        super.onStop()
    }
}
