package com.jaroapps.codebreaker.domain.engine

/**
 * Shared validation for four-digit codes used by the game engine.
 */
object CodeValidator {
    const val CODE_LENGTH = 4

    /**
     * A valid code has exactly four different ASCII decimal digits.
     * A leading zero is explicitly allowed.
     */
    fun isValid(code: String): Boolean =
        code.length == CODE_LENGTH &&
            code.all { it in '0'..'9' } &&
            code.toSet().size == CODE_LENGTH

    fun requireValid(code: String, fieldName: String = "code") {
        require(isValid(code)) {
            "$fieldName must contain exactly $CODE_LENGTH unique digits from 0 to 9."
        }
    }
}
