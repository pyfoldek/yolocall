package com.chooloo.www.chooloolib.domain.util

object Numbers {
    private const val KEY_DIGITS = 10
    private const val RUSSIAN_LENGTH = 11

    /** The same for "+7 916 …", "8 916 …" and "916 …", so one person has one note and one rule. */
    fun key(number: String): String =
        number.filter(Char::isDigit).takeLast(KEY_DIGITS).ifEmpty { number }

    /** Digits with the Russian trunk prefix 8 turned into the country code 7. */
    fun canonical(number: String): String {
        val digits = number.filter(Char::isDigit)
        val isTrunk = !number.trim().startsWith("+") && digits.length == RUSSIAN_LENGTH &&
            digits.startsWith("8")
        return if (isTrunk) "7" + digits.drop(1) else digits
    }

    fun hasPrefix(number: String, prefix: String): Boolean {
        val digits = prefix.filter(Char::isDigit)
        if (digits.isEmpty()) return false
        val isTrunk = !prefix.trim().startsWith("+") && digits.length > 1 && digits.startsWith("8")
        return canonical(number).startsWith(if (isTrunk) "7" + digits.drop(1) else digits)
    }
}
