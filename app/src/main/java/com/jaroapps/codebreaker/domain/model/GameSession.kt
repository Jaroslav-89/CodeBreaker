package com.jaroapps.codebreaker.domain.model

import java.time.LocalDate

/**
 * Domain representation of one game.
 *
 * The secret remains a String so a leading zero is never lost.
 */
data class GameSession(
    val id: String,
    val mode: GameMode,
    val challengeDate: LocalDate?,
    val generatorVersion: Int,
    val secretCode: String,
    val status: GameStatus,
    val attemptsCount: Int,
    val startedAtEpochMs: Long,
    val finishedAtEpochMs: Long? = null,
) {
    companion object {
        const val MAX_ATTEMPTS = 10
    }
}
