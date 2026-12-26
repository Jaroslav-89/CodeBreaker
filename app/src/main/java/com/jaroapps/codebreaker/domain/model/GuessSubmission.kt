package com.jaroapps.codebreaker.domain.model

/**
 * One evaluated turn and the session state that must be persisted with it.
 */
data class GuessSubmission(
    val updatedSession: GameSession,
    val guess: Guess
)
