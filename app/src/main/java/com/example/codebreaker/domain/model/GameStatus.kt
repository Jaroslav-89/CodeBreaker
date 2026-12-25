package com.example.codebreaker.domain.model

/**
 * Lifecycle state of a game session.
 */
enum class GameStatus {
    IN_PROGRESS,
    WON,
    LOST,
    EXPIRED,
}
