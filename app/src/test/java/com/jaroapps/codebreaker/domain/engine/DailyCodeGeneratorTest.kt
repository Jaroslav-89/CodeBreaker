package com.jaroapps.codebreaker.domain.engine

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyCodeGeneratorTest {
    private val generator = DailyCodeGenerator()

    @Test
    fun `matches version one golden vector for current project date`() {
        assertEquals("8905", generator.generate(LocalDate.parse("2026-12-26")))
    }

    @Test
    fun `matches version one golden vector for new year`() {
        assertEquals("5239", generator.generate(LocalDate.parse("2026-01-01")))
    }

    @Test
    fun `matches version one golden vector for leap day`() {
        assertEquals("1403", generator.generate(LocalDate.parse("2024-02-29")))
    }

    @Test
    fun `preserves a leading zero in a daily code`() {
        assertEquals("0521", generator.generate(LocalDate.parse("2026-01-15")))
    }

    @Test
    fun `same date and version always produce the same code`() {
        val date = LocalDate.parse("2025-03-08")

        assertEquals(generator.generate(date), generator.generate(date, version = 1))
        assertEquals("4061", generator.generate(date))
    }

    @Test
    fun `different dates use different deterministic seeds`() {
        val first = generator.generate(LocalDate.parse("2026-12-26"))
        val second = generator.generate(LocalDate.parse("2026-12-27"))

        assertNotEquals(first, second)
        assertTrue(CodeValidator.isValid(first))
        assertTrue(CodeValidator.isValid(second))
    }

    @Test
    fun `rejects unsupported generator versions`() {
        assertThrows(IllegalArgumentException::class.java) {
            generator.generate(LocalDate.parse("2026-12-26"), version = 2)
        }
    }
}
