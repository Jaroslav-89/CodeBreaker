package com.jaroapps.codebreaker.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jaroapps.codebreaker.data.local.entity.GuessEntity

@Dao
interface GuessDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(guess: GuessEntity): Long

    @Query(
        """
        SELECT * FROM guesses
        WHERE session_id = :sessionId
        ORDER BY attempt_number ASC
        """
    )
    suspend fun getForSession(sessionId: String): List<GuessEntity>
}
