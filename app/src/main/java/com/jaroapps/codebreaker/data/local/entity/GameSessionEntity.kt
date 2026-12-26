package com.jaroapps.codebreaker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_sessions",
    indices = [
        Index(value = ["session_key"], unique = true),
        Index(value = ["active_training_key"], unique = true),
        Index(value = ["challenge_date"])
    ]
)
data class GameSessionEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "session_key") val sessionKey: String,
    @ColumnInfo(name = "active_training_key") val activeTrainingKey: String?,
    @ColumnInfo(name = "mode") val mode: String,
    @ColumnInfo(name = "challenge_date") val challengeDate: String?,
    @ColumnInfo(name = "generator_version") val generatorVersion: Int,
    @ColumnInfo(name = "secret_code") val secretCode: String,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "attempts_count") val attemptsCount: Int,
    @ColumnInfo(name = "started_at_epoch_ms") val startedAtEpochMs: Long,
    @ColumnInfo(name = "finished_at_epoch_ms") val finishedAtEpochMs: Long?
)
