package com.jaroapps.codebreaker.domain.engine

import com.jaroapps.codebreaker.domain.model.GuessFeedback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CodeEvaluatorTest {
    @Test
    fun `calculates control example 1234 against 5831`() {
        assertEquals(
            GuessFeedback(bulls = 1, cows = 1),
            CodeEvaluator.evaluate(secretCode = "5831", guessCode = "1234"),
        )
    }

    @Test
    fun `counts three bulls and no cows`() {
        assertEquals(
            GuessFeedback(bulls = 3, cows = 0),
            CodeEvaluator.evaluate(secretCode = "5831", guessCode = "5834"),
        )
    }

    @Test
    fun `all four bulls represent an exact match`() {
        assertEquals(
            GuessFeedback(bulls = 4, cows = 0),
            CodeEvaluator.evaluate(secretCode = "5831", guessCode = "5831"),
        )
    }

    @Test
    fun `counts a correctly placed and a misplaced digit`() {
        assertEquals(
            GuessFeedback(bulls = 1, cows = 1),
            CodeEvaluator.evaluate(secretCode = "5831", guessCode = "5678"),
        )
    }

    @Test
    fun `supports a leading zero in the secret and guess`() {
        assertEquals(
            GuessFeedback(bulls = 0, cows = 4),
            CodeEvaluator.evaluate(secretCode = "0123", guessCode = "3012"),
        )
    }

    @Test
    fun `rejects codes with repeated digits`() {
        assertThrows(IllegalArgumentException::class.java) {
            CodeEvaluator.evaluate(secretCode = "1123", guessCode = "4567")
        }
    }

    @Test
    fun `rejects codes with invalid length or characters`() {
        assertThrows(IllegalArgumentException::class.java) {
            CodeEvaluator.evaluate(secretCode = "583", guessCode = "1234")
        }
        assertThrows(IllegalArgumentException::class.java) {
            CodeEvaluator.evaluate(secretCode = "58a1", guessCode = "1234")
        }
    }
}
