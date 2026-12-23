package com.chooloo.www.chooloolib.domain.repository

import com.chooloo.www.chooloolib.domain.model.PendingTrace
import kotlinx.coroutines.flow.Flow

/** What the app itself remembers about a number. It never leaves the phone. */
interface CallerExtrasRepository {
    fun note(number: String): Flow<String?>
    suspend fun setNote(number: String, note: String)

    fun isUntraced(number: String): Flow<Boolean>
    suspend fun setUntraced(number: String, isUntraced: Boolean)

    suspend fun pendingTraces(): List<PendingTrace>
    suspend fun addPendingTrace(number: String, sinceMillis: Long)
    suspend fun removePendingTrace(trace: PendingTrace)
}
