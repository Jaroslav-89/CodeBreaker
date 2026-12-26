package com.jaroapps.codebreaker.domain.repository

import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.domain.model.GuessSubmission
import java.time.LocalDate

interface GameRepository {
    suspend fun getDailySession(date: LocalDate): GameSession?
    suspend fun createDailySession(session: GameSession): GameSession
    suspend fun getActiveTrainingSession(): GameSession?
    suspend fun createTrainingSession(session: GameSession): GameSession
    suspend fun getSession(sessionId: String): GameSession?
    suspend fun getGuesses(sessionId: String): List<Guess>

    suspend fun submitGuess(
        sessionId: String,
        guessCode: String,
        submittedAtEpochMs: Long
    ): GuessSubmission

    suspend fun expirePreviousDailySessions(
        currentDate: LocalDate,
        expiredAtEpochMs: Long
    ): Int

    /** Returns only WON/LOST sessions; IN_PROGRESS and EXPIRED are excluded. */
    suspend fun getCompletedSessions(mode: GameMode? = null): List<GameSession>
}
