package com.chooloo.www.chooloolib.testing

import com.chooloo.www.chooloolib.domain.model.Recent
import com.chooloo.www.chooloolib.domain.repository.RecentRepository
import com.chooloo.www.chooloolib.domain.util.Numbers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeRecentRepository(var lastOutgoingNumber: String? = null) : RecentRepository {
    var missedCallsReadMarks = 0
    var history: List<Recent> = emptyList()
    var keptSince: Long? = null

    override fun recents(filter: String): Flow<List<Recent>> = flowOf(emptyList())

    override fun recent(recentId: Long): Flow<Recent?> = flowOf(null)

    override fun recentsOfNumbers(numbers: List<String>): Flow<List<Recent>> =
        flowOf(history.filter { it.number in numbers })

    override suspend fun lastOutgoingNumber() = lastOutgoingNumber

    override suspend fun deleteAllRecents() = Unit

    override suspend fun deleteOlderThan(dateMillis: Long) {
        keptSince = dateMillis
    }

    override suspend fun deleteSince(numberKey: String, sinceMillis: Long): Int {
        val (gone, kept) = history.partition {
            Numbers.key(it.number) == numberKey && it.dateMillis >= sinceMillis
        }
        history = kept
        return gone.size
    }

    override suspend fun markMissedCallsRead() {
        missedCallsReadMarks++
    }
}
