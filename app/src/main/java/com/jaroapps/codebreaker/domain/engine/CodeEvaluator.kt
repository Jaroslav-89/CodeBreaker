package com.jaroapps.codebreaker.domain.engine

import com.jaroapps.codebreaker.domain.model.GuessFeedback

/**
 * Pure game rule: calculate bulls and cows for a valid secret and guess.
 */
object CodeEvaluator {
    fun evaluate(secretCode: String, guessCode: String): GuessFeedback {
        CodeValidator.requireValid(secretCode, "secretCode")
        CodeValidator.requireValid(guessCode, "guessCode")

        val bulls = (0 until CodeValidator.CODE_LENGTH)
            .count { index -> secretCode[index] == guessCode[index] }
        val commonDigits = guessCode.count { digit -> digit in secretCode }

        return GuessFeedback(
            bulls = bulls,
            cows = commonDigits - bulls,
        )
    }
}
