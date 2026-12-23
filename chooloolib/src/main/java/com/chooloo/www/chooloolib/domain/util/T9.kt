package com.chooloo.www.chooloolib.domain.util

import com.chooloo.www.chooloolib.domain.model.Contact
import java.text.Normalizer

/** Finds contacts by keypad digits: "3256" matches "Егор", "3642" matches "Dogan", "916" matches a number. */
class T9(contacts: List<Contact>) {
    private class Entry(val contact: Contact, val words: List<String>, val number: String) {
        val initials = words.joinToString("") { it.take(1) }
        val whole = words.joinToString("")
    }

    private val entries = contacts.map { contact ->
        Entry(
            contact = contact,
            words = contact.name.orEmpty().split(WORD_BREAK).map(::digits).filter(String::isNotEmpty),
            number = contact.number?.let(Numbers::canonical).orEmpty(),
        )
    }

    fun search(query: String, limit: Int = LIMIT): List<Contact> {
        val digits = query.filter(Char::isDigit)
        if (digits.isEmpty()) return emptyList()
        val national = if (digits.length > 1 && digits.startsWith("8")) "7" + digits.drop(1) else null
        return entries.mapNotNull { entry -> rank(entry, digits, national)?.let { it to entry } }
            .sortedWith(compareBy({ it.first }, { !it.second.contact.isFavorite }))
            .take(limit)
            .map { it.second.contact }
    }

    private fun rank(entry: Entry, digits: String, national: String?): Int? = when {
        entry.whole.startsWith(digits) -> 0
        entry.words.any { it.startsWith(digits) } -> 1
        digits.length > 1 && entry.initials.startsWith(digits) -> 2
        entry.number.startsWith(digits) -> 3
        national != null && entry.number.startsWith(national) -> 3
        digits in entry.number -> 4
        else -> null
    }

    companion object {
        private const val LIMIT = 20
        private val WORD_BREAK = Regex("[^\\p{L}\\p{N}\\p{M}]+")
        private val KEYS = listOf(
            '2' to "abcабвгґ",
            '3' to "defдежзє",
            '4' to "ghiийклі",
            '5' to "jklмноп",
            '6' to "mnoрсту",
            '7' to "pqrsфхцч",
            '8' to "tuvшщъы",
            '9' to "wxyzьэюя",
        )
        private val DIGIT_OF: Map<Char, Char> = KEYS
            .flatMap { (digit, letters) -> letters.map { it to digit } }
            .toMap()

        fun letters(key: Char, isCyrillic: Boolean): String = when (key) {
            '0' -> "+"

            '2', '3', '4', '5', '6', '7', '8', '9' -> {
                val all = KEYS.first { it.first == key }.second.uppercase()
                if (isCyrillic) {
                    all.filter { it in 'А'..'Я' }
                } else {
                    all.filter { it in 'A'..'Z' }
                }
            }

            else -> ""
        }

        private fun digits(word: String): String =
            Normalizer.normalize(word.lowercase(), Normalizer.Form.NFD)
                .mapNotNull { if (it.isDigit()) it else DIGIT_OF[it] }
                .joinToString("")
    }
}
