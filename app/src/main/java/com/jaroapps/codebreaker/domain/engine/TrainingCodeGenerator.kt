package com.jaroapps.codebreaker.domain.engine

import java.security.SecureRandom

/**
 * Generates an unpredictable training code containing four unique digits.
 */
class TrainingCodeGenerator(
    private val secureRandom: SecureRandom = SecureRandom(),
) {
    fun generate(): String {
        val digits = ('0'..'9').toMutableList()

        // Fisher-Yates with SecureRandom gives every permutation equal probability.
        for (index in digits.lastIndex downTo 1) {
            val swapIndex = secureRandom.nextInt(index + 1)
            val current = digits[index]
            digits[index] = digits[swapIndex]
            digits[swapIndex] = current
        }

        return digits.take(CodeValidator.CODE_LENGTH).joinToString(separator = "")
    }
}
