package com.jaroapps.codebreaker.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jaroapps.codebreaker.data.local.entity.GameSessionEntity

@Dao
interface GameSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: GameSessionEntity): Long

    @Update
    suspend fun update(session: GameSessionEntity): Int

    @Query("SELECT * FROM game_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getById(sessionId: String): GameSessionEntity?

    @Query("SELECT * FROM game_sessions WHERE session_key = :sessionKey LIMIT 1")
    suspend fun getBySessionKey(sessionKey: String): GameSessionEntity?

    @Query("SELECT * FROM game_sessions WHERE active_training_key = :activeKey LIMIT 1")
    suspend fun getActiveTraining(activeKey: String): GameSessionEntity?

    @Query(
        """
        UPDATE game_sessions
        SET status = 'EXPIRED',
            finished_at_epoch_ms = :expiredAtEpochMs,
            active_training_key = NULL
        WHERE mode = 'DAILY'
          AND status = 'IN_PROGRESS'
          AND challenge_date < :currentDate
        """
    )
    suspend fun expirePreviousDailySessions(currentDate: String, expiredAtEpochMs: Long): Int

    @Query(
        """
        SELECT * FROM game_sessions
        WHERE status IN ('WON', 'LOST')
          AND (:mode IS NULL OR mode = :mode)
        ORDER BY finished_at_epoch_ms DESC
        """
    )
    suspend fun getCompletedSessions(mode: String?): List<GameSessionEntity>
}
