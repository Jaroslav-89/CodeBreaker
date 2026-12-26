package com.jaroapps.codebreaker.data.repository

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.jaroapps.codebreaker.data.local.database.AppDatabase
import com.jaroapps.codebreaker.domain.engine.DailyCodeGenerator
import com.jaroapps.codebreaker.domain.engine.SubmitGuessCalculator
import com.jaroapps.codebreaker.domain.engine.TrainingCodeGenerator
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.usecase.ExpirePreviousDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetActiveTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.GetGameStatsUseCase
import com.jaroapps.codebreaker.domain.usecase.GetTodayDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartDailyGameUseCase
import com.jaroapps.codebreaker.domain.usecase.StartTrainingGameUseCase
import com.jaroapps.codebreaker.domain.usecase.SubmitGuessUseCase
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [37], application = Application::class)
class GameRepositoryImplTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: GameRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = createRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun dailySessionIsCreatedOnceAndResumedForTheSameDate() = runBlocking {
        val useCase = StartDailyGameUseCase(repository, DailyCodeGenerator())
        val date = LocalDate.parse("2026-12-26")
        val first = useCase(date, startedAtEpochMs = 1_000L)
        val resumed = useCase(date, startedAtEpochMs = 2_000L)

        assertEquals(first.id, resumed.id)
        assertEquals(first.secretCode, resumed.secretCode)
        assertEquals(1_000L, resumed.startedAtEpochMs)
    }

    @Test
    @Config(sdk = [26])
    fun noArgumentDailyStartUsesDeviceLocalDateOnApi26() = runBlocking {
        // 23:30 UTC is 00:30 the next day in Madrid during winter.
        val instant = Instant.parse("2026-12-25T23:30:00Z")
        val clock = Clock.fixed(instant, ZoneOffset.UTC)
        val deviceZone = ZoneId.of("Europe/Madrid")
        val zoneIdProvider = { deviceZone }
        val useCase = StartDailyGameUseCase(
            repository,
            DailyCodeGenerator(),
            clock,
            zoneIdProvider,
        )

        val session = useCase()

        assertEquals(LocalDate.parse("2026-12-26"), session.challengeDate)
        assertEquals(instant.toEpochMilli(), session.startedAtEpochMs)
        assertEquals("8905", session.secretCode)
        assertEquals(
            session.id,
            GetTodayDailyGameUseCase(repository, clock, zoneIdProvider)()?.id,
        )
    }

    @Test
    fun sameInstantUsesEachDeviceCalendarDate() = runBlocking {
        val clock = Clock.fixed(
            Instant.parse("2026-12-26T20:30:00Z"),
            ZoneOffset.UTC,
        )
        val madridSession = StartDailyGameUseCase(
            repository,
            DailyCodeGenerator(),
            clock,
        ) { ZoneId.of("Europe/Madrid") }()

        val tokyoSession = StartDailyGameUseCase(
            repository,
            DailyCodeGenerator(),
            clock,
        ) { ZoneId.of("Asia/Tokyo") }()

        assertEquals(LocalDate.parse("2026-12-26"), madridSession.challengeDate)
        assertEquals(LocalDate.parse("2026-12-27"), tokyoSession.challengeDate)
        assertNotEquals(madridSession.secretCode, tokyoSession.secretCode)
    }

    @Test
    @Config(sdk = [26])
    fun expirationUsesDeviceLocalDateOnMinimumAndroidApi() = runBlocking {
        val yesterday = LocalDate.parse("2026-12-25")
        val oldSession = StartDailyGameUseCase(repository, DailyCodeGenerator())(
            date = yesterday,
            startedAtEpochMs = 1_000L,
        )
        // 23:30 UTC is 00:30 the next day in Madrid during winter.
        val clock = Clock.fixed(
            Instant.parse("2026-12-25T23:30:00Z"),
            ZoneOffset.UTC,
        )

        val currentDate = ExpirePreviousDailyGameUseCase(repository, clock) {
            ZoneId.of("Europe/Madrid")
        }()

        assertEquals(LocalDate.parse("2026-12-26"), currentDate)
        assertEquals(GameStatus.EXPIRED, repository.getSession(oldSession.id)?.status)
    }

    @Test
    fun activeTrainingIsResumedAndNewTrainingStartsAfterCompletion() = runBlocking {
        val useCase = StartTrainingGameUseCase(repository, TrainingCodeGenerator())
        val first = useCase(startedAtEpochMs = 1_000L)
        val resumed = useCase(startedAtEpochMs = 2_000L)
        assertEquals(first.id, resumed.id)
        assertEquals(first.id, GetActiveTrainingGameUseCase(repository)()?.id)

        repository.submitGuess(first.id, first.secretCode, submittedAtEpochMs = 3_000L)
        assertNull(GetActiveTrainingGameUseCase(repository)())

        val next = useCase(startedAtEpochMs = 4_000L)
        assertNotEquals(first.id, next.id)
        assertEquals(GameStatus.IN_PROGRESS, next.status)
    }

    @Test
    fun submitGuessPersistsGuessAndUpdatedSessionTogether() = runBlocking {
        val session = StartTrainingGameUseCase(repository, TrainingCodeGenerator())(1_000L)
        val result = repository.submitGuess(
            sessionId = session.id,
            guessCode = session.secretCode,
            submittedAtEpochMs = 2_000L,
        )
        val persisted = repository.getSession(session.id)
        val guesses = repository.getGuesses(session.id)

        assertEquals(1, result.updatedSession.attemptsCount)
        assertEquals(1, persisted?.attemptsCount)
        assertEquals(1, guesses.size)
        assertEquals(result.guess.guessCode, guesses.single().guessCode)
        assertTrue("Room-generated guess id should be returned.", result.guess.id > 0L)
        assertEquals(result.guess.id, guesses.single().id)
        assertEquals(GameStatus.WON, persisted?.status)
    }

    @Test
    fun submitGuessUseCaseUsesInjectedClockAndRepository() = runBlocking {
        val session = StartTrainingGameUseCase(repository, TrainingCodeGenerator())(1_000L)
        val clock = Clock.fixed(Instant.ofEpochMilli(7_500L), ZoneOffset.UTC)
        val useCase = SubmitGuessUseCase(repository, clock)

        val result = useCase(session.id, session.secretCode)

        assertEquals(7_500L, result.guess.createdAtEpochMs)
        assertEquals(1, repository.getGuesses(session.id).size)
    }

    @Test
    fun invalidGuessDoesNotPersistTheSessionOrGuess() = runBlocking {
        val session = StartTrainingGameUseCase(repository, TrainingCodeGenerator())(1_000L)

        try {
            repository.submitGuess(session.id, "1123", 2_000L)
            fail("Invalid guess should fail before persistence.")
        } catch (_: IllegalArgumentException) {
            // Expected: the transaction exits without writing either row.
        }

        assertEquals(0, repository.getSession(session.id)?.attemptsCount)
        assertTrue(repository.getGuesses(session.id).isEmpty())
    }

    @Test
    fun failedSessionUpdateRollsBackInsertedGuess() = runBlocking {
        val session = StartTrainingGameUseCase(repository, TrainingCodeGenerator())(1_000L)
        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_game_session_update
            BEFORE UPDATE ON game_sessions
            BEGIN
                SELECT RAISE(ABORT, 'Simulated session update failure');
            END
            """.trimIndent()
        )

        try {
            repository.submitGuess(
                sessionId = session.id,
                guessCode = session.secretCode,
                submittedAtEpochMs = 2_000L,
            )
            fail("A failed session update must roll back the inserted guess.")
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            // Expected: Room rolls back the transaction when the second write fails.
        }

        assertEquals(0, repository.getSession(session.id)?.attemptsCount)
        assertTrue(repository.getGuesses(session.id).isEmpty())
    }

    @Test
    fun previousUnfinishedDailySessionBecomesExpired() = runBlocking {
        val useCase = StartDailyGameUseCase(repository, DailyCodeGenerator())
        val yesterday = LocalDate.parse("2026-12-25")
        val today = LocalDate.parse("2026-12-26")
        val oldSession = useCase(yesterday, startedAtEpochMs = 1_000L)
        val todaySession = useCase(today, startedAtEpochMs = 2_000L)

        val expired = repository.getSession(oldSession.id)
        assertEquals(GameStatus.EXPIRED, expired?.status)
        assertEquals(2_000L, expired?.finishedAtEpochMs)
        assertEquals(GameStatus.IN_PROGRESS, todaySession.status)
    }

    @Test
    fun completedStatsExcludeExpiredSessionsAndSplitWinsFromLosses() = runBlocking {
        val training = StartTrainingGameUseCase(repository, TrainingCodeGenerator())
        val winner = training(startedAtEpochMs = 1_000L)
        repository.submitGuess(winner.id, winner.secretCode, submittedAtEpochMs = 2_000L)

        val loser = training(startedAtEpochMs = 3_000L)
        val noMatchGuess = "0123456789".filterNot { it in loser.secretCode }.take(4)
        repeat(10) { index ->
            repository.submitGuess(loser.id, noMatchGuess, submittedAtEpochMs = 4_000L + index)
        }

        val oldDaily = StartDailyGameUseCase(repository, DailyCodeGenerator())(
            LocalDate.parse("2026-12-25"),
            startedAtEpochMs = 20_000L,
        )
        repository.expirePreviousDailySessions(
            currentDate = LocalDate.parse("2026-12-26"),
            expiredAtEpochMs = 21_000L,
        )
        assertEquals(GameStatus.EXPIRED, repository.getSession(oldDaily.id)?.status)

        val stats = GetGameStatsUseCase(repository)(GameMode.TRAINING)
        assertEquals(2, stats.completedGames)
        assertEquals(1, stats.wins)
        assertEquals(1, stats.losses)
        assertEquals(50.0, stats.winRatePercent, 0.0)
        assertEquals(1.0, stats.averageAttemptsToWin!!, 0.0)
        assertEquals(1, stats.bestAttemptsToWin)

        val emptyStats = GetGameStatsUseCase(repository)(GameMode.DAILY)
        assertEquals(0, emptyStats.completedGames)
        assertEquals(0.0, emptyStats.winRatePercent, 0.0)
        assertNull(emptyStats.averageAttemptsToWin)
        assertNull(emptyStats.bestAttemptsToWin)
    }

    @Test
    fun repositoryReturnsGuessesInAttemptOrder() = runBlocking {
        val session = StartTrainingGameUseCase(repository, TrainingCodeGenerator())(1_000L)
        val firstGuess = "0123456789".filterNot { it in session.secretCode }.take(4)
        val secondGuess = firstGuess.reversed()

        repository.submitGuess(session.id, firstGuess, 2_000L)
        repository.submitGuess(session.id, secondGuess, 3_000L)

        val guesses = repository.getGuesses(session.id)
        assertEquals(listOf(1, 2), guesses.map { it.attemptNumber })
        assertTrue(guesses.all { it.bulls == 0 && it.cows == 0 })
    }

    @Test
    fun persistedSessionAndGuessSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "code_breaker_reopen_test.db"
        context.deleteDatabase(databaseName)

        val firstDatabase = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
        val sessionId: String

        try {
            val firstRepository = createRepository(firstDatabase)
            val session = StartTrainingGameUseCase(
                firstRepository,
                TrainingCodeGenerator(),
            )(1_000L)
            sessionId = session.id
            firstRepository.submitGuess(
                sessionId = session.id,
                guessCode = session.secretCode,
                submittedAtEpochMs = 2_000L,
            )
        } finally {
            firstDatabase.close()
        }

        val reopenedDatabase = Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
        try {
            val reopenedRepository = createRepository(reopenedDatabase)
            val restored = reopenedRepository.getSession(sessionId)
            val guesses = reopenedRepository.getGuesses(sessionId)

            assertEquals(1, restored?.attemptsCount)
            assertEquals(GameStatus.WON, restored?.status)
            assertEquals(1, guesses.size)
            assertEquals("5831".length, guesses.single().guessCode.length)
        } finally {
            reopenedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun createRepository(database: AppDatabase) = GameRepositoryImpl(
        database = database,
        gameSessionDao = database.gameSessionDao(),
        guessDao = database.guessDao(),
        submitGuessCalculator = SubmitGuessCalculator(),
    )
}
