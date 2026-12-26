package com.jaroapps.codebreaker.domain.model

/**
 * Feedback for one guess: bulls are digits in the correct position,
 * cows are digits present in the secret but placed elsewhere.
 */
data class GuessFeedback(
    val bulls: Int,
    val cows: Int,
) {
    init {
        require(bulls in 0..CODE_LENGTH) { "Bulls must be between 0 and $CODE_LENGTH." }
        require(cows in 0..CODE_LENGTH) { "Cows must be between 0 and $CODE_LENGTH." }
        require(bulls + cows <= CODE_LENGTH) { "Bulls and cows cannot exceed $CODE_LENGTH." }
    }

    private companion object {
        const val CODE_LENGTH = 4
    }
}
