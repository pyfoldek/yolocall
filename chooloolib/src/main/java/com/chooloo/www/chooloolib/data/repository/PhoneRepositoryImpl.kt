package com.chooloo.www.chooloolib.data.repository

import android.Manifest.permission.READ_CONTACTS
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.provider.ContactsContract
import android.provider.ContactsContract.PhoneLookup as PhoneLookupContract
import android.util.Log
import com.chooloo.www.chooloolib.data.source.ContentQuery
import com.chooloo.www.chooloolib.data.source.ContentSource
import com.chooloo.www.chooloolib.di.IoDispatcher
import com.chooloo.www.chooloolib.domain.model.PhoneLookup
import com.chooloo.www.chooloolib.domain.repository.PhoneRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Optional
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class PhoneRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentSource: ContentSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PhoneRepository {
    private val cache = ConcurrentHashMap<String, Optional<PhoneLookup>>()
    private val isObserving = AtomicBoolean(false)

    override suspend fun lookup(number: String): PhoneLookup? = withContext(ioDispatcher) {
        if (number.isBlank() || !canReadContacts()) return@withContext null
        runCatching { cachedQuery(number) }
            .onFailure { Log.e(TAG, "Contact lookup failed", it) }
            .getOrNull()
    }

    override suspend fun isKnown(number: String): Boolean? = withContext(ioDispatcher) {
        if (!canReadContacts()) return@withContext null
        runCatching { cachedQuery(number) != null }
            .onFailure { Log.e(TAG, "Contact check failed", it) }
            .getOrNull()
    }

    private fun canReadContacts() =
        context.checkSelfPermission(READ_CONTACTS) == PERMISSION_GRANTED

    private fun cachedQuery(number: String): PhoneLookup? {
        // Observe before the first read, so a change made in between still clears the cache.
        if (isObserving.compareAndSet(false, true)) {
            contentSource.onChange(ContactsContract.AUTHORITY_URI) { cache.clear() }
        }
        return cache.getOrPut(number) { Optional.ofNullable(query(number)) }.orElse(null)
    }

    private fun query(number: String): PhoneLookup? =
        contentSource.queryAll(
            ContentQuery(
                uri = Uri.withAppendedPath(
                    PhoneLookupContract.CONTENT_FILTER_URI,
                    Uri.encode(number),
                ),
                projection = arrayOf(
                    PhoneLookupContract.TYPE,
                    PhoneLookupContract.LABEL,
                    PhoneLookupContract.PHOTO_URI,
                    PhoneLookupContract.CONTACT_ID,
                    PhoneLookupContract.DISPLAY_NAME,
                ),
            ),
        ) { row ->
            PhoneLookup(
                contactId = row.long(PhoneLookupContract.CONTACT_ID),
                name = row.string(PhoneLookupContract.DISPLAY_NAME),
                label = row.string(PhoneLookupContract.LABEL),
                type = row.int(PhoneLookupContract.TYPE),
                photoUri = row.string(PhoneLookupContract.PHOTO_URI),
            )
        }.firstOrNull()

    private companion object {
        const val TAG = "PhoneRepository"
    }
}
