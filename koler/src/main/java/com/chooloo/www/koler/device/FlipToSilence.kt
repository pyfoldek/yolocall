package com.chooloo.www.koler.device

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.telecom.TelecomManager
import android.util.Log
import com.chooloo.www.chooloolib.di.ApplicationScope
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.koler.domain.enum.CallState
import com.chooloo.www.koler.domain.repository.CallRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** Quiets the ringtone when a ringing phone is turned face down. The sensor runs only then. */
@Singleton
class FlipToSilence @Inject constructor(
    @ApplicationContext context: Context,
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val callRepository: CallRepository,
    private val preferenceRepository: PreferenceRepository,
    private val telecomManager: TelecomManager,
) {
    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private var job: Job? = null
    private var hasFacedUp = false

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val z = event.values[2]
            // A phone that already lay face down has to be lifted first, or it would never ring.
            if (z > FACE_UP) hasFacedUp = true
            if (z < FACE_DOWN && hasFacedUp) {
                stopListening()
                silence()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun attach() {
        job?.cancel()
        job = applicationScope.launch(Dispatchers.Main.immediate) {
            combine(callRepository.calls, preferenceRepository.settings) { calls, settings ->
                settings.isFlipToSilenceEnabled && calls.any { it.state == CallState.INCOMING }
            }.distinctUntilChanged().collect { if (it) startListening() else stopListening() }
        }
    }

    fun detach() {
        job?.cancel()
        job = null
        stopListening()
    }

    private fun startListening() {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        hasFacedUp = false
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    private fun stopListening() {
        sensorManager.unregisterListener(listener)
    }

    // Allowed for the default dialer, and in-call services are bound only for it.
    @SuppressLint("MissingPermission")
    private fun silence() {
        runCatching { telecomManager.silenceRinger() }
            .onFailure { Log.e(TAG, "Failed silencing the ringer", it) }
    }

    private companion object {
        const val TAG = "FlipToSilence"
        const val FACE_UP = -4f
        const val FACE_DOWN = -8.5f
    }
}
