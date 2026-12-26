package com.jaroapps.codebreaker.domain.model

data class GameStats(
    val completedGames: Int,
    val wins: Int,
    val losses: Int,
    val winRatePercent: Double,
    val averageAttemptsToWin: Double?,
    val bestAttemptsToWin: Int?
) {
    init {
        require(completedGames >= 0)
        require(wins >= 0)
        require(losses >= 0)
        require(wins + losses == completedGames)
        require(winRatePercent in 0.0..100.0)
        require(averageAttemptsToWin == null || averageAttemptsToWin >= 1.0)
        require(bestAttemptsToWin == null || bestAttemptsToWin in 1..MAX_ATTEMPTS)
    }

    private companion object {
        const val MAX_ATTEMPTS = 10
    }
}
