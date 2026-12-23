package com.chooloo.www.chooloolib.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.chooloo.www.chooloolib.domain.model.PendingTrace
import com.chooloo.www.chooloolib.domain.repository.CallerExtrasRepository
import com.chooloo.www.chooloolib.domain.util.Numbers
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class CallerExtrasRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : CallerExtrasRepository {
    override fun note(number: String): Flow<String?> =
        dataStore.data.map { it[noteKey(number)] }.distinctUntilChanged()

    override suspend fun setNote(number: String, note: String) {
        dataStore.edit {
            val key = noteKey(number)
            it -= key
            if (note.isNotBlank()) it[key] = note.trim()
        }
    }

    override fun isUntraced(number: String): Flow<Boolean> =
        dataStore.data.map { Numbers.key(number) in it[UNTRACED].orEmpty() }.distinctUntilChanged()

    override suspend fun setUntraced(number: String, isUntraced: Boolean) {
        val key = Numbers.key(number)
        dataStore.edit {
            val current = it[UNTRACED].orEmpty()
            it[UNTRACED] = if (isUntraced) current + key else current - key
        }
    }

    override suspend fun pendingTraces(): List<PendingTrace> =
        dataStore.data.first()[PENDING_TRACES].orEmpty().mapNotNull(::decode)

    override suspend fun addPendingTrace(number: String, sinceMillis: Long) {
        val trace = PendingTrace(Numbers.key(number), sinceMillis)
        dataStore.edit { it[PENDING_TRACES] = it[PENDING_TRACES].orEmpty() + encode(trace) }
    }

    override suspend fun removePendingTrace(trace: PendingTrace) {
        dataStore.edit { it[PENDING_TRACES] = it[PENDING_TRACES].orEmpty() - encode(trace) }
    }

    private fun noteKey(number: String) = stringPreferencesKey("note_${Numbers.key(number)}")

    private fun encode(trace: PendingTrace) = "${trace.sinceMillis}|${trace.numberKey}"

    private fun decode(value: String): PendingTrace? =
        value.substringBefore('|').toLongOrNull()
            ?.let { PendingTrace(value.substringAfter('|'), it) }

    private companion object {
        val UNTRACED = stringSetPreferencesKey("untraced")
        val PENDING_TRACES = stringSetPreferencesKey("pending_traces")
    }
}
