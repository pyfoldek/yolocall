package com.chooloo.www.chooloolib.domain.util

import com.chooloo.www.chooloolib.domain.model.Contact
import org.junit.Assert.assertEquals
import org.junit.Test

class T9Test {
    private val t9 = T9(
        listOf(
            Contact(id = 1, name = "Егор Жуков", number = "+7 916 111-22-33"),
            Contact(id = 2, name = "Dogan", number = "555"),
            Contact(id = 3, name = "Мария Егорова", number = "8 (495) 000-11-22"),
        ),
    )

    private fun ids(query: String) = t9.search(query).map { it.id }

    @Test
    fun `finds names by letters in both alphabets, first word first`() {
        assertEquals(listOf(1L, 3L), ids("3256"))
        assertEquals(listOf(2L), ids("36426"))
    }

    @Test
    fun `finds numbers with 8 and 7 as the same prefix`() {
        assertEquals(listOf(1L), ids("8916"))
        assertEquals(listOf(1L), ids("7916"))
        assertEquals(listOf(3L), ids("8495"))
    }

    @Test
    fun `finds nothing without digits`() {
        assertEquals(emptyList<Long>(), ids("+"))
    }

    @Test
    fun `number key ignores the country prefix`() {
        assertEquals(Numbers.key("+7 916 111-22-33"), Numbers.key("89161112233"))
    }
}
