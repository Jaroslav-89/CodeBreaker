package com.jaroapps.codebreaker.domain.engine

import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class SubmitGuessCalculatorTest {
    private val calculator = SubmitGuessCalculator()

    @Test
    fun `increments attempt count and keeps a non-winning session active`() {
        val result = calculator.calculate(session(), "1234", 1_000L)

        assertEquals(1, result.guess.attemptNumber)
        assertEquals(1, result.updatedSession.attemptsCount)
        assertEquals(GameStatus.IN_PROGRESS, result.updatedSession.status)
        assertNull(result.updatedSession.finishedAtEpochMs)
        assertEquals(1, result.guess.bulls)
        assertEquals(1, result.guess.cows)
    }

    @Test
    fun `four bulls finish the session as won`() {
        val result = calculator.calculate(session(), "5831", 2_000L)

        assertEquals(GameStatus.WON, result.updatedSession.status)
        assertEquals(1, result.updatedSession.attemptsCount)
        assertEquals(2_000L, result.updatedSession.finishedAtEpochMs)
        assertEquals(4, result.guess.bulls)
        assertEquals(0, result.guess.cows)
    }

    @Test
    fun `tenth unsuccessful guess finishes the session as lost`() {
        val result = calculator.calculate(session().copy(attemptsCount = 9), "1245", 10_000L)

        assertEquals(GameStatus.LOST, result.updatedSession.status)
        assertEquals(10, result.updatedSession.attemptsCount)
        assertEquals(10_000L, result.updatedSession.finishedAtEpochMs)
    }

    @Test
    fun `rejects a guess after a session is finished`() {
        assertThrows(IllegalStateException::class.java) {
            calculator.calculate(
                session().copy(status = GameStatus.WON, finishedAtEpochMs = 3_000L),
                "1234",
                4_000L,
            )
        }
    }

    @Test
    fun `rejects invalid guess codes`() {
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(session(), "1123", 1_000L)
        }
    }

    private fun session() = GameSession(
        id = "test-session",
        mode = GameMode.TRAINING,
        challengeDate = null,
        generatorVersion = 0,
        secretCode = "5831",
        status = GameStatus.IN_PROGRESS,
        attemptsCount = 0,
        startedAtEpochMs = 0L,
    )
}
