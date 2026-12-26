package com.jaroapps.codebreaker.domain.model

/**
 * A submitted combination and its calculated feedback.
 *
 * The default id (0) allows Room to assign a generated database id later,
 * while keeping the domain model independent from Room.
 */
data class Guess(
    val id: Long = 0L,
    val sessionId: String,
    val attemptNumber: Int,
    val guessCode: String,
    val bulls: Int,
    val cows: Int,
    val createdAtEpochMs: Long,
) {
    val feedback: GuessFeedback
        get() = GuessFeedback(bulls = bulls, cows = cows)
}
