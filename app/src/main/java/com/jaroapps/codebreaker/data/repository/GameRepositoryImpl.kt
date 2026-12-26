package com.jaroapps.codebreaker.data.repository

import androidx.room.withTransaction
import com.jaroapps.codebreaker.data.local.database.AppDatabase
import com.jaroapps.codebreaker.data.local.database.GameSessionDao
import com.jaroapps.codebreaker.data.local.database.GuessDao
import com.jaroapps.codebreaker.data.mapper.ACTIVE_TRAINING_KEY
import com.jaroapps.codebreaker.data.mapper.toDomain
import com.jaroapps.codebreaker.data.mapper.toEntity
import com.jaroapps.codebreaker.domain.engine.SubmitGuessCalculator
import com.jaroapps.codebreaker.domain.model.GameMode
import com.jaroapps.codebreaker.domain.model.GameSession
import com.jaroapps.codebreaker.domain.model.Guess
import com.jaroapps.codebreaker.domain.model.GuessSubmission
import com.jaroapps.codebreaker.domain.repository.GameRepository
import java.time.LocalDate

class GameRepositoryImpl(
    private val database: AppDatabase,
    private val gameSessionDao: GameSessionDao,
    private val guessDao: GuessDao,
    private val submitGuessCalculator: SubmitGuessCalculator,
) : GameRepository {

    override suspend fun getDailySession(date: LocalDate): GameSession? =
        gameSessionDao.getBySessionKey(dailySessionKey(date))?.toDomain()

    override suspend fun createDailySession(session: GameSession): GameSession {
        require(session.mode == GameMode.DAILY) { "Expected a DAILY session." }
        val date = requireNotNull(session.challengeDate) {
            "Daily session requires a date."
        }
        val key = dailySessionKey(date)

        return database.withTransaction {
            // Keep expiry and daily-session creation atomic for racing starts.
            gameSessionDao.expirePreviousDailySessions(
                currentDate = date.toString(),
                expiredAtEpochMs = session.startedAtEpochMs,
            )
            gameSessionDao.getBySessionKey(key)?.let { return@withTransaction it.toDomain() }

            val insertedId = gameSessionDao.insert(session.toEntity(sessionKey = key))
            if (insertedId == -1L) {
                val existing = gameSessionDao.getBySessionKey(key)
                    ?: error("Daily session insert conflicted, but no session was found.")
                existing.toDomain()
            } else {
                requireNotNull(gameSessionDao.getById(session.id)) {
                    "Inserted daily session could not be read back."
                }.toDomain()
            }
        }
    }

    override suspend fun getActiveTrainingSession(): GameSession? =
        gameSessionDao.getActiveTraining(ACTIVE_TRAINING_KEY)?.toDomain()

    override suspend fun createTrainingSession(session: GameSession): GameSession {
        require(session.mode == GameMode.TRAINING) { "Expected a TRAINING session." }
        require(session.challengeDate == null) {
            "Training session cannot have a challenge date."
        }

        return database.withTransaction {
            gameSessionDao.getActiveTraining(ACTIVE_TRAINING_KEY)?.let {
                return@withTransaction it.toDomain()
            }
            val insertedId = gameSessionDao.insert(session.toEntity())
            if (insertedId == -1L) {
                val active = gameSessionDao.getActiveTraining(ACTIVE_TRAINING_KEY)
                    ?: error("Training session insert conflicted, but no active session was found.")
                active.toDomain()
            } else {
                requireNotNull(gameSessionDao.getById(session.id)) {
                    "Inserted training session could not be read back."
                }.toDomain()
            }
        }
    }

    override suspend fun getSession(sessionId: String): GameSession? =
        gameSessionDao.getById(sessionId)?.toDomain()

    override suspend fun getGuesses(sessionId: String): List<Guess> =
        guessDao.getForSession(sessionId).map { it.toDomain() }

    override suspend fun submitGuess(
        sessionId: String,
        guessCode: String,
        submittedAtEpochMs: Long,
    ): GuessSubmission = database.withTransaction {
        val persistedSession = requireNotNull(gameSessionDao.getById(sessionId)) {
            "Game session '$sessionId' does not exist."
        }
        val submission = submitGuessCalculator.calculate(
            session = persistedSession.toDomain(),
            guessCode = guessCode,
            submittedAtEpochMs = submittedAtEpochMs,
        )

        // If either write fails, Room rolls back both changes.
        val persistedGuessId = guessDao.insert(submission.guess.toEntity())
        val updatedRows = gameSessionDao.update(
            submission.updatedSession.toEntity(sessionKey = persistedSession.sessionKey)
        )
        check(updatedRows == 1) {
            "Expected to update one game session, but updated $updatedRows."
        }

        submission.copy(guess = submission.guess.copy(id = persistedGuessId))
    }

    override suspend fun expirePreviousDailySessions(
        currentDate: LocalDate,
        expiredAtEpochMs: Long,
    ): Int = database.withTransaction {
        gameSessionDao.expirePreviousDailySessions(
            currentDate = currentDate.toString(),
            expiredAtEpochMs = expiredAtEpochMs,
        )
    }

    override suspend fun getCompletedSessions(mode: GameMode?): List<GameSession> =
        gameSessionDao.getCompletedSessions(mode?.name).map { it.toDomain() }

    private fun dailySessionKey(date: LocalDate): String = "daily:$date"
}
