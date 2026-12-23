package com.chooloo.www.koler.domain.usecase

import android.util.Log
import com.chooloo.www.chooloolib.di.ApplicationScope
import com.chooloo.www.chooloolib.domain.repository.CallerExtrasRepository
import com.chooloo.www.chooloolib.domain.usecase.SweepHistory
import com.chooloo.www.chooloolib.domain.util.Numbers
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** After a call ends, removes it from the log if it had to leave no trace. */
@Singleton
class ForgetCall @Inject constructor(
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val callerExtrasRepository: CallerExtrasRepository,
    private val sweepHistory: SweepHistory,
) {
    fun onCallEnded(number: String?, createdAtMillis: Long) {
        applicationScope.launch {
            runCatching { forget(number, createdAtMillis) }
                .onFailure { Log.e(TAG, "Failed forgetting a call", it) }
        }
    }

    private suspend fun forget(number: String?, createdAtMillis: Long) {
        if (number.isNullOrEmpty()) return sweepHistory()
        if (callerExtrasRepository.isUntraced(number).first()) {
            callerExtrasRepository.addPendingTrace(number, createdAtMillis - CLOCK_MARGIN_MILLIS)
        }
        val key = Numbers.key(number)
        suspend fun pending() =
            callerExtrasRepository.pendingTraces().filter { it.numberKey == key }
        // Telecom writes the log entry some time after the call, on its own thread.
        for (wait in RETRIES) {
            if (pending().isEmpty()) break
            delay(wait)
            sweepHistory()
        }
        // Without an entry by now there won't be one, and a later call must not vanish instead.
        pending().forEach { callerExtrasRepository.removePendingTrace(it) }
        sweepHistory()
    }

    private companion object {
        const val TAG = "ForgetCall"
        const val CLOCK_MARGIN_MILLIS = 1000L
        val RETRIES = listOf(1.seconds, 2.seconds, 4.seconds, 8.seconds, 15.seconds)
    }
}
