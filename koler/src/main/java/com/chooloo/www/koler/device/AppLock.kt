package com.chooloo.www.koler.device

import android.app.Activity
import android.app.KeyguardManager
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import com.chooloo.www.chooloolib.R
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Remembers whether the owner has unlocked the app. A new process always starts locked. */
@Singleton
class AppLock @Inject constructor() {
    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private var leftAt: Long? = null

    fun onLeave() {
        leftAt = SystemClock.elapsedRealtime()
    }

    fun onReturn() {
        val away = leftAt?.let { SystemClock.elapsedRealtime() - it } ?: 0
        if (away > GRACE_MILLIS) _isUnlocked.value = false
        leftAt = null
    }

    fun requestUnlock(activity: Activity) {
        // With no screen lock left on the phone there is nothing to ask for.
        if (!activity.getSystemService(KeyguardManager::class.java).isDeviceSecure) {
            _isUnlocked.value = true
            return
        }
        val builder = BiometricPrompt.Builder(activity)
            .setTitle(activity.getString(R.string.lock_title))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL,
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setDeviceCredentialAllowed(true)
        }
        builder.build().authenticate(
            CancellationSignal(),
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult,
                ) {
                    _isUnlocked.value = true
                }
            },
        )
    }

    private companion object {
        const val GRACE_MILLIS = 15_000L
    }
}
