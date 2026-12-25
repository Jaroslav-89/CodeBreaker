package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class SubmitGuessUseCaseTest {
    private val useCase = SubmitGuessUseCase()

    @Test
    fun `increments attempt count and keeps a non-winning session active`() {
        val result = useCase(
            session = session(),
            guessCode = "1234",
            createdAtEpochMs = 1_000L,
        )

        assertEquals(1, result.guess.attemptNumber)
        assertEquals(1, result.updatedSession.attemptsCount)
        assertEquals(GameStatus.IN_PROGRESS, result.updatedSession.status)
        assertNull(result.updatedSession.finishedAtEpochMs)
        assertEquals(1, result.guess.bulls)
        assertEquals(1, result.guess.cows)
    }

    @Test
    fun `four bulls finish the session as won`() {
        val result = useCase(
            session = session(),
            guessCode = "5831",
            createdAtEpochMs = 2_000L,
        )

        assertEquals(GameStatus.WON, result.updatedSession.status)
        assertEquals(1, result.updatedSession.attemptsCount)
        assertEquals(2_000L, result.updatedSession.finishedAtEpochMs)
        assertEquals(4, result.guess.bulls)
        assertEquals(0, result.guess.cows)
    }

    @Test
    fun `tenth unsuccessful guess finishes the session as lost`() {
        val initial = session().copy(attemptsCount = 9)
        val result = useCase(
            session = initial,
            guessCode = "1234",
            createdAtEpochMs = 10_000L,
        )

        assertEquals(GameStatus.LOST, result.updatedSession.status)
        assertEquals(10, result.updatedSession.attemptsCount)
        assertEquals(10_000L, result.updatedSession.finishedAtEpochMs)
    }

    @Test
    fun `rejects a guess after a session is finished`() {
        assertThrows(IllegalStateException::class.java) {
            useCase(
                session = session().copy(
                    status = GameStatus.WON,
                    finishedAtEpochMs = 3_000L,
                ),
                guessCode = "1234",
                createdAtEpochMs = 4_000L,
            )
        }
    }

    @Test
    fun `rejects invalid guess codes`() {
        assertThrows(IllegalArgumentException::class.java) {
            useCase(
                session = session(),
                guessCode = "1123",
                createdAtEpochMs = 1_000L,
            )
        }
    }

    private fun session() = GameSession(
        id = "test-session",
        mode = GameMode.TRAINING,
        challengeDate = null,
        generatorVersion = DailyCodeGeneratorVersion,
        secretCode = "5831",
        status = GameStatus.IN_PROGRESS,
        attemptsCount = 0,
        startedAtEpochMs = 0L,
    )

    private companion object {
        const val DailyCodeGeneratorVersion = 1
    }
}
