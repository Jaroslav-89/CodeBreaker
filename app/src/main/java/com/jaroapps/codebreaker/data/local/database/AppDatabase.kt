package com.jaroapps.codebreaker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jaroapps.codebreaker.data.local.entity.GameSessionEntity
import com.jaroapps.codebreaker.data.local.entity.GuessEntity

@Database(
    entities = [GameSessionEntity::class, GuessEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameSessionDao(): GameSessionDao
    abstract fun guessDao(): GuessDao

    companion object {
        const val DATABASE_NAME = "code_breaker.db"
    }
}
