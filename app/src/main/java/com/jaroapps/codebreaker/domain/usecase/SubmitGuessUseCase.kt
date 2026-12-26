package com.jaroapps.codebreaker.domain.usecase

import com.jaroapps.codebreaker.domain.model.GuessSubmission
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.Clock

/**
 * Application use case. GameRepository owns the atomic read-calculate-write
 * transaction; this class supplies the current timestamp.
 */
class SubmitGuessUseCase(
    private val gameRepository: GameRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend operator fun invoke(
        sessionId: String,
        guessCode: String,
    ): GuessSubmission = gameRepository.submitGuess(
        sessionId = sessionId,
        guessCode = guessCode,
        submittedAtEpochMs = clock.millis(),
    )

    /** Explicit timestamp overload for deterministic tests. */
    suspend operator fun invoke(
        sessionId: String,
        guessCode: String,
        submittedAtEpochMs: Long,
    ): GuessSubmission = gameRepository.submitGuess(
        sessionId = sessionId,
        guessCode = guessCode,
        submittedAtEpochMs = submittedAtEpochMs,
    )
}
