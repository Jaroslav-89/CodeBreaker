package com.jaroapps.codebreaker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "guesses",
    foreignKeys = [
        ForeignKey(
            entity = GameSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["session_id"]),
        Index(value = ["session_id", "attempt_number"], unique = true)
    ]
)
data class GuessEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "attempt_number") val attemptNumber: Int,
    @ColumnInfo(name = "guess_code") val guessCode: String,
    @ColumnInfo(name = "bulls") val bulls: Int,
    @ColumnInfo(name = "cows") val cows: Int,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long
)
