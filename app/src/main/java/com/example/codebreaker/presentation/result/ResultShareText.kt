package com.example.codebreaker.presentation.result

import com.example.codebreaker.domain.model.GameMode
import com.example.codebreaker.domain.model.GameSession

/**
 * Share only the outcome summary. Never include a secret or submitted code,
 * especially for the shared daily challenge.
 */
internal fun buildResultShareText(session: GameSession): String {
    val modeLabel = when (session.mode) {
        GameMode.DAILY -> "Код дня"
        GameMode.TRAINING -> "Тренировка"
    }
    return "Я разгадал код в Code Breaker!\nРежим: $modeLabel\nПопыток: ${session.attemptsCount}"
}
