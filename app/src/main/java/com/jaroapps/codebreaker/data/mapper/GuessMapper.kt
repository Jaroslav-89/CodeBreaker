package com.jaroapps.codebreaker.data.mapper

import com.jaroapps.codebreaker.data.local.entity.GuessEntity
import com.jaroapps.codebreaker.domain.model.Guess

internal fun GuessEntity.toDomain(): Guess = Guess(
    id = id,
    sessionId = sessionId,
    attemptNumber = attemptNumber,
    guessCode = guessCode,
    bulls = bulls,
    cows = cows,
    createdAtEpochMs = createdAtEpochMs
)

internal fun Guess.toEntity(): GuessEntity = GuessEntity(
    id = id,
    sessionId = sessionId,
    attemptNumber = attemptNumber,
    guessCode = guessCode,
    bulls = bulls,
    cows = cows,
    createdAtEpochMs = createdAtEpochMs
)
