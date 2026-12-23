package com.chooloo.www.koler.notification

import android.app.KeyguardManager
import android.content.Context
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Tells whether notifications must keep the caller's name to themselves right now. */
class CallerMask @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferenceRepository: PreferenceRepository,
) {
    suspend fun isOn(): Boolean =
        preferenceRepository.settings.first().isCallerHiddenWhenLocked &&
            context.getSystemService(KeyguardManager::class.java).isKeyguardLocked
}
