package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.domain.model.GuessSubmission
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SubmitGuessUseCaseTest {
    @Test
    fun `forwards injected clock timestamp through repository interface`() = runBlocking {
        val repository = RecordingGameRepository()
        val clock = Clock.fixed(Instant.ofEpochMilli(12_345L), ZoneOffset.UTC)
        val useCase = SubmitGuessUseCase(repository, clock)

        useCase("training-session", "1234")

        assertEquals(12_345L, repository.submittedAtEpochMs)
        assertEquals("training-session", repository.submittedSessionId)
        assertEquals("1234", repository.submittedGuess)
    }

    @Test
    fun `allows explicit timestamp for deterministic callers`() = runBlocking {
        val repository = RecordingGameRepository()
        val useCase = SubmitGuessUseCase(repository, Clock.systemUTC())

        useCase("training-session", "1234", submittedAtEpochMs = 55L)

        assertEquals(55L, repository.submittedAtEpochMs)
    }

    private class RecordingGameRepository : GameRepository {
        var submittedAtEpochMs: Long? = null
        var submittedSessionId: String? = null
        var submittedGuess: String? = null

        override suspend fun submitGuess(
            sessionId: String,
            guessCode: String,
            submittedAtEpochMs: Long,
        ): GuessSubmission {
            this.submittedAtEpochMs = submittedAtEpochMs
            submittedSessionId = sessionId
            submittedGuess = guessCode
            val session = GameSession(
                id = sessionId,
                mode = GameMode.TRAINING,
                challengeDate = null,
                generatorVersion = 0,
                secretCode = "5831",
                status = GameStatus.IN_PROGRESS,
                attemptsCount = 0,
                startedAtEpochMs = 0L,
            )
            return GuessSubmission(
                updatedSession = session,
                guess = Guess(
                    sessionId = sessionId,
                    attemptNumber = 1,
                    guessCode = guessCode,
                    bulls = 0,
                    cows = 0,
                    createdAtEpochMs = submittedAtEpochMs,
                ),
            )
        }

        override suspend fun getDailySession(date: LocalDate): GameSession? = error("Not used")
        override suspend fun createDailySession(session: GameSession): GameSession = error("Not used")
        override suspend fun getActiveTrainingSession(): GameSession? = error("Not used")
        override suspend fun createTrainingSession(session: GameSession): GameSession = error("Not used")
        override suspend fun getSession(sessionId: String): GameSession? = error("Not used")
        override suspend fun getGuesses(sessionId: String): List<Guess> = error("Not used")
        override suspend fun expirePreviousDailySessions(
            currentDate: LocalDate,
            expiredAtEpochMs: Long,
        ): Int = error("Not used")
        override suspend fun getCompletedSessions(mode: GameMode?): List<GameSession> = error("Not used")
    }
}
