package com.example.codebreaker.domain.usecase

import com.example.codebreaker.domain.engine.CodeEvaluator
import com.example.codebreaker.domain.model.GameSession
import com.example.codebreaker.domain.model.GameStatus
import com.example.codebreaker.domain.model.Guess

/**
 * Applies one guess to an in-memory domain session.
 *
 * Persistence and the atomic Room transaction are intentionally left to the
 * repository layer added in the local-persistence stage.
 */
class SubmitGuessUseCase {
    operator fun invoke(
        session: GameSession,
        guessCode: String,
        createdAtEpochMs: Long,
    ): GuessSubmission {
        check(session.status == GameStatus.IN_PROGRESS) {
            "A guess can only be submitted while the session is in progress."
        }
        require(session.attemptsCount in 0 until MAX_ATTEMPTS) {
            "The session has no attempts remaining."
        }

        val feedback = CodeEvaluator.evaluate(
            secretCode = session.secretCode,
            guessCode = guessCode,
        )
        val attemptNumber = session.attemptsCount + 1
        val newStatus = when {
            feedback.bulls == CODE_LENGTH -> GameStatus.WON
            attemptNumber == MAX_ATTEMPTS -> GameStatus.LOST
            else -> GameStatus.IN_PROGRESS
        }

        val guess = Guess(
            sessionId = session.id,
            attemptNumber = attemptNumber,
            guessCode = guessCode,
            bulls = feedback.bulls,
            cows = feedback.cows,
            createdAtEpochMs = createdAtEpochMs,
        )
        val updatedSession = session.copy(
            attemptsCount = attemptNumber,
            status = newStatus,
            finishedAtEpochMs = if (newStatus == GameStatus.IN_PROGRESS) {
                null
            } else {
                createdAtEpochMs
            },
        )

        return GuessSubmission(
            updatedSession = updatedSession,
            guess = guess,
        )
    }

    companion object {
        const val MAX_ATTEMPTS = 10
        const val CODE_LENGTH = 4
    }
}

/**
 * Domain result used by the persistence layer to store the guess and updated
 * session in a single transaction.
 */
data class GuessSubmission(
    val updatedSession: GameSession,
    val guess: Guess,
)
