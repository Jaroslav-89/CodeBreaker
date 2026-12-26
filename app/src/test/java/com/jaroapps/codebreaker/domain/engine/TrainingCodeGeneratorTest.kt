package com.jaroapps.codebreaker.domain.engine

import java.security.SecureRandom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingCodeGeneratorTest {
    @Test
    fun `generates four unique decimal digits`() {
        val generator = TrainingCodeGenerator()

        repeat(1_000) {
            val code = generator.generate()
            assertTrue("Invalid generated code: $code", CodeValidator.isValid(code))
        }
    }

    @Test
    fun `allows a leading zero`() {
        val generator = TrainingCodeGenerator(IdentityShuffleSecureRandom())

        assertEquals("0123", generator.generate())
    }

    private class IdentityShuffleSecureRandom : SecureRandom() {
        override fun nextInt(bound: Int): Int = bound - 1
    }
}
