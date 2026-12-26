package com.jaroapps.codebreaker.presentation.game

import androidx.lifecycle.ViewModel
import com.jaroapps.codebreaker.domain.engine.DailyCodeGenerator
import com.jaroapps.codebreaker.domain.engine.SubmitGuessCalculator
import com.jaroapps.codebreaker.domain.engine.TrainingCodeGenerator
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.domain.model.GuessSubmission
import com.jaroapps.codebreaker.domain.repository.GameRepository
import com.jaroapps.codebreaker.domain.usecase.GetActiveTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameHistoryUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameStatsUseCase
import com.jaroapps.codebreaker.domain.usecase.GetTodayDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.SubmitGuessUseCase
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val mainDispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeGameRepository
    private val clock = MutableClock(
        Instant.parse("2026-12-26T22:59:00Z"),
    )
    private var deviceZone = ZoneId.of("Europe/Madrid")
    private val deviceZoneProvider: () -> ZoneId = { deviceZone }

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
        repository = FakeGameRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun duplicateDigitsAreIgnoredAndDeleteRemovesLastDigit() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.startTrainingGame()
        advanceUntilIdle()

        viewModel.addDigit('1')
        viewModel.addDigit('1')
        viewModel.addDigit('2')
        viewModel.addDigit('3')
        viewModel.addDigit('4')
        viewModel.addDigit('5')

        assertEquals("1234", viewModel.uiState.value.currentInput)

        viewModel.removeLastDigit()

        assertEquals("123", viewModel.uiState.value.currentInput)
        assertFalse(viewModel.uiState.value.canSubmit)
    }

    @Test
    fun correctGuessIsPersistedAndOpensResultScreen() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.startTrainingGame()
        advanceUntilIdle()

        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        secret.forEach(viewModel::addDigit)
        assertTrue(viewModel.uiState.value.canSubmit)

        viewModel.submitGuess()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(GameRoute.RESULT, state.route)
        assertEquals(GameStatus.WON, state.session?.status)
        assertEquals(secret, state.guesses.single().guessCode)
        assertEquals(1, state.session?.attemptsCount)
        assertEquals(1, repository.getGuesses(requireNotNull(state.session).id).size)
    }

    @Test
    fun resultRetainsEverySubmittedGuessForTheHistoryButton() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.startTrainingGame()
        advanceUntilIdle()

        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        val wrongGuess = secret[1].toString() + secret[0] + secret.substring(2)

        wrongGuess.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        assertEquals(GameRoute.GAME, viewModel.uiState.value.route)

        secret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(GameRoute.RESULT, state.route)
        assertEquals(2, state.guesses.size)
        assertEquals(listOf(1, 2), state.guesses.map { it.attemptNumber })
        assertEquals(wrongGuess, state.guesses[0].guessCode)
        assertEquals(secret, state.guesses[1].guessCode)
    }

    @Test
    fun homeRefreshExpiresPreviousDailySessions() = runTest {
        val yesterday = LocalDate.parse("2026-12-25")
        val oldSession = GameSession(
            id = "daily:$yesterday",
            mode = GameMode.DAILY,
            challengeDate = yesterday,
            generatorVersion = 1,
            secretCode = "1234",
            status = GameStatus.IN_PROGRESS,
            attemptsCount = 2,
            startedAtEpochMs = 1L,
        )
        repository.createDailySession(oldSession)

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(
            GameStatus.EXPIRED,
            repository.getDailySession(yesterday)?.status,
        )
        assertEquals(null, repository.getDailySession(LocalDate.parse("2026-12-26")))
        assertEquals(GameRoute.HOME, viewModel.uiState.value.route)
    }

    @Test
    fun activeDailyGameExpiresWhenDeviceLocalMidnightPassesWhileGameIsOpen() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.startDailyGame()
        advanceUntilIdle()
        val previousDate = requireNotNull(viewModel.uiState.value.session?.challengeDate)

        clock.setInstant(Instant.parse("2026-12-26T23:01:00Z"))
        viewModel.refreshHomeForCurrentDay()
        advanceUntilIdle()

        assertEquals(GameRoute.HOME, viewModel.uiState.value.route)
        assertEquals(null, viewModel.uiState.value.session)
        assertEquals(
            GameStatus.EXPIRED,
            repository.getDailySession(previousDate)?.status,
        )
        assertEquals("НАЧАТЬ ИСПЫТАНИЕ", viewModel.uiState.value.dailyActionLabel)
    }

    @Test
    fun staleDailyGuessAfterDeviceLocalMidnightIsRejectedBeforePersistence() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.startDailyGame()
        advanceUntilIdle()
        val staleSession = requireNotNull(viewModel.uiState.value.session)
        staleSession.secretCode.forEach(viewModel::addDigit)

        clock.setInstant(Instant.parse("2026-12-26T23:01:00Z"))
        viewModel.submitGuess()
        advanceUntilIdle()

        assertEquals(GameRoute.HOME, viewModel.uiState.value.route)
        assertEquals(
            GameStatus.EXPIRED,
            repository.getDailySession(requireNotNull(staleSession.challengeDate))?.status,
        )
        assertTrue(repository.getGuesses(staleSession.id).isEmpty())
    }

    @Test
    fun failedNewTrainingStartKeepsResultAndExposesErrorMessage() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.startTrainingGame()
        advanceUntilIdle()
        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        secret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        assertEquals(GameRoute.RESULT, viewModel.uiState.value.route)

        repository.failNextTrainingCreation = true
        viewModel.startTrainingGame()
        advanceUntilIdle()

        assertEquals(GameRoute.RESULT, viewModel.uiState.value.route)
        assertEquals(
            "Не удалось открыть игру. Повторите попытку.",
            viewModel.uiState.value.errorMessage,
        )
        assertFalse(viewModel.uiState.value.isBusy)
    }

    @Test
    fun dailyCardReflectsAvailableActiveAndCompletedStates() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals("НАЧАТЬ ИСПЫТАНИЕ", viewModel.uiState.value.dailyActionLabel)
        assertTrue(viewModel.uiState.value.canOpenDaily)

        viewModel.startDailyGame()
        advanceUntilIdle()
        viewModel.returnHome()
        advanceUntilIdle()

        assertEquals(GameStatus.IN_PROGRESS, viewModel.uiState.value.dailySession?.status)
        assertEquals("ПРОДОЛЖИТЬ", viewModel.uiState.value.dailyActionLabel)
        assertTrue(viewModel.uiState.value.canOpenDaily)

        viewModel.startDailyGame()
        advanceUntilIdle()
        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        secret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        viewModel.returnHome()
        advanceUntilIdle()

        assertEquals(GameStatus.WON, viewModel.uiState.value.dailySession?.status)
        assertEquals("ВЫПОЛНЕНО", viewModel.uiState.value.dailyActionLabel)
        assertFalse(viewModel.uiState.value.canOpenDaily)
    }

    @Test
    fun dailyCardRefreshesWhenTheDeviceLocalDateChangesWhileHomeIsVisible() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.startDailyGame()
        advanceUntilIdle()
        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        secret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        viewModel.returnHome()
        advanceUntilIdle()

        assertEquals(GameStatus.WON, viewModel.uiState.value.dailySession?.status)
        assertEquals("ВЫПОЛНЕНО", viewModel.uiState.value.dailyActionLabel)

        // 22:59 UTC is 23:59 in Madrid; crossing 23:00 UTC starts a new day.
        clock.setInstant(Instant.parse("2026-12-26T23:01:00Z"))
        viewModel.refreshHomeForCurrentDay()
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.dailySession)
        assertEquals("НАЧАТЬ ИСПЫТАНИЕ", viewModel.uiState.value.dailyActionLabel)
        assertTrue(viewModel.uiState.value.canOpenDaily)

        viewModel.startDailyGame()
        advanceUntilIdle()
        assertEquals(
            LocalDate.parse("2026-12-27"),
            viewModel.uiState.value.session?.challengeDate,
        )
    }

    @Test
    fun changingDeviceTimeZoneRefreshesTheDailyChallengeDate() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        deviceZone = ZoneId.of("Europe/Madrid")
        viewModel.startDailyGame()
        advanceUntilIdle()
        assertEquals(
            LocalDate.parse("2026-12-26"),
            viewModel.uiState.value.session?.challengeDate,
        )
        viewModel.returnHome()
        advanceUntilIdle()

        // At the same instant, Tokyo has already entered the next local date.
        deviceZone = ZoneId.of("Asia/Tokyo")
        viewModel.refreshHomeForCurrentDay()
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.dailySession)
        viewModel.startDailyGame()
        advanceUntilIdle()
        assertEquals(
            LocalDate.parse("2026-12-27"),
            viewModel.uiState.value.session?.challengeDate,
        )
    }

    @Test
    fun statisticsLoadsOverallAndModeSpecificResults() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.startTrainingGame()
        advanceUntilIdle()
        val trainingSecret = requireNotNull(viewModel.uiState.value.session).secretCode
        trainingSecret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        viewModel.returnHome()
        advanceUntilIdle()

        viewModel.startDailyGame()
        advanceUntilIdle()
        val dailySecret = requireNotNull(viewModel.uiState.value.session).secretCode
        dailySecret.forEach(viewModel::addDigit)
        viewModel.submitGuess()
        advanceUntilIdle()
        viewModel.returnHome()
        advanceUntilIdle()

        viewModel.openStatistics()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(GameRoute.STATISTICS, state.route)
        assertEquals(2, state.stats.completedGames)
        assertEquals(2, state.stats.wins)
        assertEquals(1, state.dailyStats.completedGames)
        assertEquals(1, state.dailyStats.wins)
        assertEquals(1, state.trainingStats.completedGames)
        assertEquals(1, state.trainingStats.wins)
    }

    @Test
    fun returnHomeDoesNotDiscardAnInFlightGuess() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.startTrainingGame()
        advanceUntilIdle()

        val secret = requireNotNull(viewModel.uiState.value.session).secretCode
        secret.forEach(viewModel::addDigit)
        repository.submitGuessGate = CompletableDeferred()

        viewModel.submitGuess()
        assertTrue(viewModel.uiState.value.isBusy)

        viewModel.returnHome()

        assertEquals(GameRoute.GAME, viewModel.uiState.value.route)
        assertTrue(viewModel.uiState.value.isBusy)

        repository.submitGuessGate?.complete(Unit)
        advanceUntilIdle()

        assertEquals(GameRoute.RESULT, viewModel.uiState.value.route)
        assertFalse(viewModel.uiState.value.isBusy)
    }

    private fun createViewModel(): GameViewModel =
        GameViewModel(
            startDailyGameUseCase = StartDailyGameUseCase(repository, DailyCodeGenerator(), clock, deviceZoneProvider),
            startTrainingGameUseCase = StartTrainingGameUseCase(repository, TrainingCodeGenerator(), clock),
            getActiveTrainingGameUseCase = GetActiveTrainingGameUseCase(repository),
            getTodayDailyGameUseCase = GetTodayDailyGameUseCase(repository, clock, deviceZoneProvider),
            expirePreviousDailyGameUseCase = ExpirePreviousDailyGameUseCase(repository, clock, deviceZoneProvider),
            getGameHistoryUseCase = GetGameHistoryUseCase(repository),
            getGameStatsUseCase = GetGameStatsUseCase(repository),
            submitGuessUseCase = SubmitGuessUseCase(repository, clock),
        )

    private class MutableClock(
        private var currentInstant: Instant,
        private val currentZone: ZoneId = ZoneOffset.UTC,
    ) : Clock() {
        override fun getZone(): ZoneId = currentZone

        override fun withZone(zone: ZoneId): Clock =
            MutableClock(currentInstant, zone)

        override fun instant(): Instant = currentInstant

        fun setInstant(value: Instant) {
            currentInstant = value
        }
    }

    private class FakeGameRepository : GameRepository {
        private val sessions = linkedMapOf<String, GameSession>()
        private val guesses = mutableMapOf<String, MutableList<Guess>>()
        private val calculator = SubmitGuessCalculator()
        private var nextGuessId = 1L
        var submitGuessGate: CompletableDeferred<Unit>? = null
        var failNextTrainingCreation: Boolean = false

        override suspend fun getDailySession(date: LocalDate): GameSession? =
            sessions.values.firstOrNull { it.mode == GameMode.DAILY && it.challengeDate == date }

        override suspend fun createDailySession(session: GameSession): GameSession {
            getDailySession(requireNotNull(session.challengeDate))?.let { return it }
            sessions[session.id] = session
            return session
        }

        override suspend fun getActiveTrainingSession(): GameSession? =
            sessions.values.firstOrNull {
                it.mode == GameMode.TRAINING && it.status == GameStatus.IN_PROGRESS
            }

        override suspend fun createTrainingSession(session: GameSession): GameSession {
            if (failNextTrainingCreation) {
                failNextTrainingCreation = false
                throw IllegalStateException("Simulated training creation failure")
            }
            getActiveTrainingSession()?.let { return it }
            sessions[session.id] = session
            return session
        }

        override suspend fun getSession(sessionId: String): GameSession? = sessions[sessionId]

        override suspend fun getGuesses(sessionId: String): List<Guess> =
            guesses[sessionId].orEmpty().toList()

        override suspend fun submitGuess(
            sessionId: String,
            guessCode: String,
            submittedAtEpochMs: Long,
        ): GuessSubmission {
            submitGuessGate?.await()
            val session = requireNotNull(sessions[sessionId])
            val calculated = calculator.calculate(session, guessCode, submittedAtEpochMs)
            val storedGuess = calculated.guess.copy(id = nextGuessId++)
            guesses.getOrPut(sessionId) { mutableListOf() }.add(storedGuess)
            sessions[sessionId] = calculated.updatedSession
            return calculated.copy(guess = storedGuess)
        }

        override suspend fun expirePreviousDailySessions(
            currentDate: LocalDate,
            expiredAtEpochMs: Long,
        ): Int {
            val oldSessions = sessions.values.filter {
                it.mode == GameMode.DAILY &&
                    it.status == GameStatus.IN_PROGRESS &&
                    it.challengeDate != null &&
                    it.challengeDate < currentDate
            }
            oldSessions.forEach { session ->
                sessions[session.id] = session.copy(
                    status = GameStatus.EXPIRED,
                    finishedAtEpochMs = expiredAtEpochMs,
                )
            }
            return oldSessions.size
        }

        override suspend fun getCompletedSessions(mode: GameMode?): List<GameSession> =
            sessions.values.filter {
                (it.status == GameStatus.WON || it.status == GameStatus.LOST) &&
                    (mode == null || it.mode == mode)
            }
    }
}
