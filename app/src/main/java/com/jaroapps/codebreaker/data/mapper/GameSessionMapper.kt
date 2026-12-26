package com.jaroapps.codebreaker.data.mapper

import com.jaroapps.codebreaker.data.local.entity.GameSessionEntity
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.GameStatus
import java.time.LocalDate

internal const val ACTIVE_TRAINING_KEY = "training:active"

internal fun GameSessionEntity.toDomain(): GameSession = GameSession(
    id = id,
    mode = GameMode.valueOf(mode),
    challengeDate = challengeDate?.let { LocalDate.parse(it) },
    generatorVersion = generatorVersion,
    secretCode = secretCode,
    status = GameStatus.valueOf(status),
    attemptsCount = attemptsCount,
    startedAtEpochMs = startedAtEpochMs,
    finishedAtEpochMs = finishedAtEpochMs
)

internal fun GameSession.toEntity(sessionKey: String = defaultSessionKey()): GameSessionEntity =
    GameSessionEntity(
        id = id,
        sessionKey = sessionKey,
        activeTrainingKey = if (mode == GameMode.TRAINING && status == GameStatus.IN_PROGRESS) {
            ACTIVE_TRAINING_KEY
        } else {
            null
        },
        mode = mode.name,
        challengeDate = challengeDate?.toString(),
        generatorVersion = generatorVersion,
        secretCode = secretCode,
        status = status.name,
        attemptsCount = attemptsCount,
        startedAtEpochMs = startedAtEpochMs,
        finishedAtEpochMs = finishedAtEpochMs
    )

private fun GameSession.defaultSessionKey(): String = when (mode) {
    GameMode.DAILY -> "daily:${requireNotNull(challengeDate) { "Daily session requires challengeDate." }}"
    GameMode.TRAINING -> "training:$id"
}
