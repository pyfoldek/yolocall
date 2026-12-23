package com.chooloo.www.chooloolib.testing

import com.chooloo.www.chooloolib.domain.model.PendingTrace
import com.chooloo.www.chooloolib.domain.repository.CallerExtrasRepository
import com.chooloo.www.chooloolib.domain.util.Numbers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeCallerExtrasRepository : CallerExtrasRepository {
    private val notes = MutableStateFlow<Map<String, String>>(emptyMap())
    private val untraced = MutableStateFlow<Set<String>>(emptySet())
    val traces = mutableListOf<PendingTrace>()

    override fun note(number: String): Flow<String?> = notes.map { it[Numbers.key(number)] }

    override suspend fun setNote(number: String, note: String) =
        notes.update { it + (Numbers.key(number) to note) }

    override fun isUntraced(number: String): Flow<Boolean> =
        untraced.map { Numbers.key(number) in it }

    override suspend fun setUntraced(number: String, isUntraced: Boolean) = untraced.update {
        if (isUntraced) it + Numbers.key(number) else it - Numbers.key(number)
    }

    override suspend fun pendingTraces(): List<PendingTrace> = traces.toList()

    override suspend fun addPendingTrace(number: String, sinceMillis: Long) {
        traces += PendingTrace(Numbers.key(number), sinceMillis)
    }

    override suspend fun removePendingTrace(trace: PendingTrace) {
        traces -= trace
    }
}
