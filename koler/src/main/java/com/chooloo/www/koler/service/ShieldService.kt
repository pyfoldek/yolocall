package com.chooloo.www.koler.service

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import com.chooloo.www.chooloolib.di.ApplicationScope
import com.chooloo.www.chooloolib.domain.enum.ScreeningMode
import com.chooloo.www.chooloolib.domain.usecase.ScreenCall
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Telecom asks here about every incoming call before the phone rings. */
@AndroidEntryPoint
class ShieldService : CallScreeningService() {
    @Inject lateinit var screenCall: ScreenCall

    @Inject @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }
        applicationScope.launch {
            // Any doubt lets the call ring: a missed important call is worse than a spam one.
            val mode = runCatching {
                withTimeoutOrNull(TIMEOUT) { screenCall(callDetails.handle?.schemeSpecificPart) }
            }
                .onFailure { Log.e(TAG, "Failed screening a call", it) }
                .getOrNull() ?: ScreeningMode.RING
            respondToCall(callDetails, responseOf(mode))
        }
    }

    private fun responseOf(mode: ScreeningMode): CallResponse = CallResponse.Builder()
        .apply {
            when (mode) {
                ScreeningMode.RING -> Unit

                ScreeningMode.SILENCE -> setSilenceCall(true)

                ScreeningMode.REJECT ->
                    setDisallowCall(true)
                        .setRejectCall(true)
                        .setSkipNotification(true)
            }
        }
        .build()

    private companion object {
        const val TAG = "ShieldService"
        val TIMEOUT = 3.seconds
    }
}
