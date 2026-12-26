package com.jaroapps.codebreaker.domain.engine

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Deterministic daily code generator.
 *
 * Version 1 is a public, reproducible algorithm, not a server-side anti-cheat
 * mechanism. Once released, its output must not change.
 */
class DailyCodeGenerator {
    fun generate(
        date: LocalDate,
        version: Int = CURRENT_VERSION,
    ): String {
        require(version > 0) { "Generator version must be positive." }

        return when (version) {
            1 -> generateVersion1(date)
            else -> throw IllegalArgumentException("Unsupported daily generator version: $version")
        }
    }

    private fun generateVersion1(date: LocalDate): String {
        val seed = "codebreaker:daily:v1:${date.format(DateTimeFormatter.ISO_LOCAL_DATE)}"
        val digest = MessageDigest.getInstance(SHA_256)
            .digest(seed.toByteArray(Charsets.UTF_8))

        var state = ByteBuffer.wrap(digest, 0, Int.SIZE_BYTES)
            .order(ByteOrder.BIG_ENDIAN)
            .int
        if (state == 0) {
            state = ZERO_STATE_FALLBACK
        }

        val digits = ('0'..'9').toMutableList()

        // Fisher-Yates; xorshift32 supplies one unsigned value per swap.
        for (index in digits.lastIndex downTo 1) {
            state = nextXorshift32(state)
            val unsignedState = state.toLong() and UNSIGNED_INT_MASK
            val swapIndex = (unsignedState % (index + 1).toLong()).toInt()

            val current = digits[index]
            digits[index] = digits[swapIndex]
            digits[swapIndex] = current
        }

        return digits.take(CodeValidator.CODE_LENGTH).joinToString(separator = "")
    }

    private fun nextXorshift32(currentState: Int): Int {
        var state = currentState
        state = state xor (state shl 13)
        state = state xor (state ushr 17)
        state = state xor (state shl 5)
        return state
    }

    companion object {
        const val CURRENT_VERSION = 1

        private const val SHA_256 = "SHA-256"
        private const val ZERO_STATE_FALLBACK: Int = 0x6D2B79F5
        private const val UNSIGNED_INT_MASK = 0xFFFF_FFFFL
    }
}
