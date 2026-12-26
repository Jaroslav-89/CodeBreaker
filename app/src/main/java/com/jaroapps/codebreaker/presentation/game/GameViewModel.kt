package com.jaroapps.codebreaker.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.usecase.GetActiveTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameHistoryUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameStatsUseCase
import com.jaroapps.codebreaker.domain.usecase.GetTodayDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.SubmitGuessUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val startDailyGameUseCase: StartDailyGameUseCase,
    private val startTrainingGameUseCase: StartTrainingGameUseCase,
    private val getActiveTrainingGameUseCase: GetActiveTrainingGameUseCase,
    private val getTodayDailyGameUseCase: GetTodayDailyGameUseCase,
    private val expirePreviousDailyGameUseCase: ExpirePreviousDailyGameUseCase,
    private val getGameHistoryUseCase: GetGameHistoryUseCase,
    private val getGameStatsUseCase: GetGameStatsUseCase,
    private val submitGuessUseCase: SubmitGuessUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        refreshHome()
    }

    /**
     * Refresh the home data when the Activity resumes or Moscow's daily
     * challenge date changes. The UI remains authoritative from Room.
     */
    fun refreshHomeForCurrentDay() {
        val state = _uiState.value
        if (state.isBusy) return

        when {
            state.route == GameRoute.HOME -> refreshHome()
            state.route == GameRoute.GAME && state.session?.mode == GameMode.DAILY ->
                refreshActiveDailyGameForCurrentDay()
        }
    }

    private fun refreshActiveDailyGameForCurrentDay() {
        _uiState.update { it.copy(isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val currentDate = expirePreviousDailyGameUseCase()
                val activeSession = _uiState.value.session
                if (
                    activeSession?.mode == GameMode.DAILY &&
                    activeSession.challengeDate?.isBefore(currentDate) == true
                ) {
                    _uiState.update {
                        it.copy(
                            route = GameRoute.HOME,
                            session = null,
                            guesses = emptyList(),
                            currentInput = "",
                            isBusy = false,
                            errorMessage = null,
                        )
                    }
                    refreshHome()
                } else {
                    _uiState.update { it.copy(isBusy = false) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = "Не удалось обновить ежедневное испытание. Попробуйте ещё раз.",
                    )
                }
            }
        }
    }

    fun startDailyGame() {
        if (!_uiState.value.canOpenDaily) return
        openGame { startDailyGameUseCase() }
    }

    fun startTrainingGame() {
        openGame { startTrainingGameUseCase() }
    }

    fun openRules() {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(
                route = GameRoute.RULES,
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    fun openStatistics() {
        if (_uiState.value.isBusy) return
        _uiState.update {
            it.copy(isBusy = true, isLoading = false, errorMessage = null)
        }

        viewModelScope.launch {
            try {
                val overall = getGameStatsUseCase()
                val daily = getGameStatsUseCase(GameMode.DAILY)
                val training = getGameStatsUseCase(GameMode.TRAINING)
                _uiState.update {
                    it.copy(
                        route = GameRoute.STATISTICS,
                        stats = overall,
                        dailyStats = daily,
                        trainingStats = training,
                        isBusy = false,
                        errorMessage = null,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = "Не удалось загрузить статистику. Попробуйте ещё раз.",
                    )
                }
            }
        }
    }

    fun addDigit(digit: Char) {
        if (digit !in '0'..'9') return
        _uiState.update { state ->
            if (
                state.route != GameRoute.GAME ||
                state.session?.status != GameStatus.IN_PROGRESS ||
                state.isBusy ||
                state.currentInput.length >= 4 ||
                digit in state.currentInput
            ) {
                state
            } else {
                state.copy(
                    currentInput = state.currentInput + digit,
                    errorMessage = null,
                )
            }
        }
    }

    fun removeLastDigit() {
        _uiState.update { state ->
            if (state.route != GameRoute.GAME || state.isBusy || state.currentInput.isEmpty()) {
                state
            } else {
                state.copy(
                    currentInput = state.currentInput.dropLast(1),
                    errorMessage = null,
                )
            }
        }
    }

    fun submitGuess() {
        val current = _uiState.value
        val session = current.session ?: return
        if (!current.canSubmit) return
        val guessCode = current.currentInput

        _uiState.update { it.copy(isBusy = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                if (session.mode == GameMode.DAILY) {
                    val currentDate = expirePreviousDailyGameUseCase()
                    if (session.challengeDate?.isBefore(currentDate) == true) {
                        _uiState.update {
                            it.copy(
                                route = GameRoute.HOME,
                                session = null,
                                guesses = emptyList(),
                                currentInput = "",
                                isBusy = false,
                                errorMessage = null,
                            )
                        }
                        refreshHome()
                        return@launch
                    }
                }

                val submission = submitGuessUseCase(
                    sessionId = session.id,
                    guessCode = guessCode,
                )
                val updatedStats = if (submission.updatedSession.status == GameStatus.IN_PROGRESS) {
                    _uiState.value.stats
                } else {
                    try {
                        getGameStatsUseCase()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        _uiState.value.stats
                    }
                }

                _uiState.update { state ->
                    state.copy(
                        route = routeFor(submission.updatedSession.status),
                        session = submission.updatedSession,
                        guesses = state.guesses + submission.guess,
                        currentInput = "",
                        stats = updatedStats,
                        isBusy = false,
                        errorMessage = null,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = "Не удалось сохранить попытку. Проверьте соединение с базой и повторите.",
                    )
                }
            }
        }
    }

    fun returnHome() {
        // Do not discard an in-flight write: its completion must update the
        // same game screen rather than overwrite a newer route/session.
        if (_uiState.value.isBusy) return

        _uiState.update {
            it.copy(
                route = GameRoute.HOME,
                session = null,
                guesses = emptyList(),
                currentInput = "",
                isBusy = false,
                errorMessage = null,
            )
        }
        refreshHome()
    }

    private fun openGame(start: suspend () -> GameSession) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true, isLoading = false, errorMessage = null) }

        viewModelScope.launch {
            try {
                val session = start()
                val guesses = getGameHistoryUseCase(session.id)
                _uiState.update {
                    it.copy(
                        route = routeFor(session.status),
                        session = session,
                        guesses = guesses,
                        currentInput = "",
                        isBusy = false,
                        errorMessage = null,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        errorMessage = "Не удалось открыть игру. Повторите попытку.",
                    )
                }
            }
        }
    }

    private fun refreshHome() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                expirePreviousDailyGameUseCase()
                val activeTraining = getActiveTrainingGameUseCase()
                val todayDaily = getTodayDailyGameUseCase()
                val stats = getGameStatsUseCase()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        hasActiveTraining = activeTraining != null,
                        dailySession = todayDaily,
                        stats = stats,
                        errorMessage = null,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Не удалось загрузить данные. Играть всё равно можно.",
                    )
                }
            }
        }
    }

    private fun routeFor(status: GameStatus): GameRoute =
        if (status == GameStatus.WON || status == GameStatus.LOST) {
            GameRoute.RESULT
        } else {
            GameRoute.GAME
        }
}

class GameViewModelFactory(
    private val startDailyGameUseCase: StartDailyGameUseCase,
    private val startTrainingGameUseCase: StartTrainingGameUseCase,
    private val getActiveTrainingGameUseCase: GetActiveTrainingGameUseCase,
    private val getTodayDailyGameUseCase: GetTodayDailyGameUseCase,
    private val expirePreviousDailyGameUseCase: ExpirePreviousDailyGameUseCase,
    private val getGameHistoryUseCase: GetGameHistoryUseCase,
    private val getGameStatsUseCase: GetGameStatsUseCase,
    private val submitGuessUseCase: SubmitGuessUseCase,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(GameViewModel::class.java)) {
            "Unknown ViewModel class: " + modelClass.name
        }
        return GameViewModel(
            startDailyGameUseCase = startDailyGameUseCase,
            startTrainingGameUseCase = startTrainingGameUseCase,
            getActiveTrainingGameUseCase = getActiveTrainingGameUseCase,
            getTodayDailyGameUseCase = getTodayDailyGameUseCase,
            expirePreviousDailyGameUseCase = expirePreviousDailyGameUseCase,
            getGameHistoryUseCase = getGameHistoryUseCase,
            getGameStatsUseCase = getGameStatsUseCase,
            submitGuessUseCase = submitGuessUseCase,
        ) as T
    }
}
