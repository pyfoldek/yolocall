package com.chooloo.www.chooloolib.domain.usecase

import com.chooloo.www.chooloolib.domain.enum.HistoryRetention
import com.chooloo.www.chooloolib.domain.enum.RecentType
import com.chooloo.www.chooloolib.domain.model.Recent
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.testing.FakeCallerExtrasRepository
import com.chooloo.www.chooloolib.testing.FakePreferenceRepository
import com.chooloo.www.chooloolib.testing.FakeRecentRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SweepHistoryTest {
    private val recents = FakeRecentRepository()
    private val extras = FakeCallerExtrasRepository()

    private suspend fun sweep(now: Long, settings: Settings = Settings()) =
        SweepHistory(recents, FakePreferenceRepository(settings), extras)(now)

    @Test
    fun `only the untraced call goes away`() = runTest {
        val before = Recent(1, "+79161112233", 500, RecentType.OUTGOING)
        val other = Recent(2, "+79160000000", 1500, RecentType.OUTGOING)
        val untraced = Recent(3, "89161112233", 1500, RecentType.OUTGOING)
        recents.history = listOf(before, other, untraced)
        extras.addPendingTrace("+7 916 111-22-33", 1000)

        sweep(now = 2000)

        assertEquals(listOf(before, other), recents.history)
        assertEquals(0, extras.traces.size)
        assertNull(recents.keptSince)
    }

    @Test
    fun `trace waits for its log entry but not forever`() = runTest {
        extras.addPendingTrace("111", 1000)

        sweep(now = 2000)
        assertEquals(1, extras.traces.size)

        sweep(now = 1000 + 25 * HOUR)
        assertEquals(0, extras.traces.size)
    }

    @Test
    fun `old calls are deleted by the chosen period`() = runTest {
        sweep(now = 100 * 24 * HOUR, Settings(historyRetention = HistoryRetention.WEEK))

        assertEquals(93 * 24 * HOUR, recents.keptSince)
    }

    private companion object {
        const val HOUR = 60 * 60 * 1000L
    }
}
