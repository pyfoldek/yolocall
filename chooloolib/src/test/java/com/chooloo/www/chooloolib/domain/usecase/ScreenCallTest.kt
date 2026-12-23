package com.chooloo.www.chooloolib.domain.usecase

import com.chooloo.www.chooloolib.domain.enum.RecentType
import com.chooloo.www.chooloolib.domain.enum.ScreeningMode
import com.chooloo.www.chooloolib.domain.model.PhoneLookup
import com.chooloo.www.chooloolib.domain.model.Recent
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.testing.FakePhoneRepository
import com.chooloo.www.chooloolib.testing.FakePreferenceRepository
import com.chooloo.www.chooloolib.testing.FakeRecentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenCallTest {
    private val phones = FakePhoneRepository(mapOf(FRIEND to PhoneLookup(1, "Dana")))
    private val recents = FakeRecentRepository()

    private suspend fun screen(settings: Settings, number: String?) =
        ScreenCall(FakePreferenceRepository(settings), phones, recents)(number, NOW)

    @Test
    fun `everybody rings by default`() = runTest {
        assertEquals(ScreeningMode.RING, screen(Settings(), STRANGER))
        assertEquals(ScreeningMode.RING, screen(Settings(), null))
    }

    @Test
    fun `strangers are rejected and contacts ring`() = runTest {
        val settings = Settings(strangers = ScreeningMode.REJECT)

        assertEquals(ScreeningMode.REJECT, screen(settings, STRANGER))
        assertEquals(ScreeningMode.RING, screen(settings, FRIEND))
    }

    @Test
    fun `nobody is a stranger when contacts can't be read`() = runTest {
        phones.canRead = false

        assertEquals(
            ScreeningMode.RING,
            screen(Settings(strangers = ScreeningMode.REJECT), STRANGER),
        )
    }

    @Test
    fun `second call within three minutes rings`() = runTest {
        val settings = Settings(strangers = ScreeningMode.SILENCE)
        recents.history = listOf(Recent(1, STRANGER, NOW - 60_000, RecentType.MISSED))
        assertEquals(ScreeningMode.RING, screen(settings, STRANGER))

        recents.history = listOf(Recent(1, STRANGER, NOW - 600_000, RecentType.MISSED))
        assertEquals(ScreeningMode.SILENCE, screen(settings, STRANGER))
    }

    @Test
    fun `prefix blocks strangers in either notation but not contacts`() = runTest {
        val settings = Settings(blockedPrefixes = setOf("8 495", "+7 900"))

        assertEquals(ScreeningMode.REJECT, screen(settings, STRANGER))
        assertEquals(ScreeningMode.RING, screen(settings, FRIEND))
        assertEquals(ScreeningMode.RING, screen(settings, "+74991112233"))
    }

    @Test
    fun `hidden numbers have their own rule`() = runTest {
        assertEquals(
            ScreeningMode.SILENCE,
            screen(Settings(hiddenNumbers = ScreeningMode.SILENCE), ""),
        )
    }

    private companion object {
        const val NOW = 10_000_000L
        const val STRANGER = "+74951112233"
        const val FRIEND = "+79001112233"
    }
}
