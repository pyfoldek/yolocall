package com.chooloo.www.chooloolib.domain.repository

import com.chooloo.www.chooloolib.domain.model.Recent
import kotlinx.coroutines.flow.Flow

interface RecentRepository {
    fun recents(filter: String): Flow<List<Recent>>
    fun recent(recentId: Long): Flow<Recent?>
    fun recentsOfNumbers(numbers: List<String>): Flow<List<Recent>>
    suspend fun lastOutgoingNumber(): String?
    suspend fun deleteAllRecents()
    suspend fun deleteOlderThan(dateMillis: Long)

    /** Deletes the calls with [numberKey] made since [sinceMillis] and returns how many there were. */
    suspend fun deleteSince(numberKey: String, sinceMillis: Long): Int
    suspend fun markMissedCallsRead()
}
