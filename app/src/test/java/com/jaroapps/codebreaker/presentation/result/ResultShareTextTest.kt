package com.jaroapps.codebreaker.presentation.result

import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ResultShareTextTest {
    @Test
    fun dailyResultShareDoesNotExposeTheSecretCode() {
        val secret = "8905"
        val session = GameSession(
            id = "daily:2026-12-26",
            mode = GameMode.DAILY,
            challengeDate = LocalDate.parse("2026-12-26"),
            generatorVersion = 1,
            secretCode = secret,
            status = GameStatus.WON,
            attemptsCount = 4,
            startedAtEpochMs = 1L,
        )

        val text = buildResultShareText(session)

        assertTrue(text.contains("Код дня"))
        assertTrue(text.contains("Попыток: 4"))
        assertFalse(text.contains(secret))
    }

    @Test
    fun trainingResultShareContainsOnlySummaryFields() {
        val secret = "0521"
        val session = GameSession(
            id = "training:one",
            mode = GameMode.TRAINING,
            challengeDate = null,
            generatorVersion = 0,
            secretCode = secret,
            status = GameStatus.WON,
            attemptsCount = 2,
            startedAtEpochMs = 1L,
        )

        val text = buildResultShareText(session)

        assertTrue(text.contains("Тренировка"))
        assertTrue(text.contains("Попыток: 2"))
        assertFalse(text.contains(secret))
    }
}
