package com.jaroapps.codebreaker.domain.engine

import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.domain.model.GuessSubmission

/**
 * Pure business rule for applying a guess to a session.
 *
 * The repository invokes this calculator inside its Room transaction so
 * calculation always uses the latest persisted session state.
 */
class SubmitGuessCalculator {
    fun calculate(
        session: GameSession,
        guessCode: String,
        submittedAtEpochMs: Long,
    ): GuessSubmission {
        check(session.status == GameStatus.IN_PROGRESS) {
            "A guess can only be submitted while the session is in progress."
        }
        require(session.attemptsCount in 0 until GameSession.MAX_ATTEMPTS) {
            "The session has no attempts remaining."
        }

        val feedback = CodeEvaluator.evaluate(
            secretCode = session.secretCode,
            guessCode = guessCode,
        )
        val attemptNumber = session.attemptsCount + 1
        val newStatus = when {
            feedback.bulls == CodeValidator.CODE_LENGTH -> GameStatus.WON
            attemptNumber == GameSession.MAX_ATTEMPTS -> GameStatus.LOST
            else -> GameStatus.IN_PROGRESS
        }

        val guess = Guess(
            sessionId = session.id,
            attemptNumber = attemptNumber,
            guessCode = guessCode,
            bulls = feedback.bulls,
            cows = feedback.cows,
            createdAtEpochMs = submittedAtEpochMs,
        )
        val updatedSession = session.copy(
            attemptsCount = attemptNumber,
            status = newStatus,
            finishedAtEpochMs = if (newStatus == GameStatus.IN_PROGRESS) {
                null
            } else {
                submittedAtEpochMs
            },
        )

        return GuessSubmission(
            updatedSession = updatedSession,
            guess = guess,
        )
    }
}
