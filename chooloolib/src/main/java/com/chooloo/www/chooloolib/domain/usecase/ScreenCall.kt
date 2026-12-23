package com.chooloo.www.chooloolib.domain.usecase

import com.chooloo.www.chooloolib.domain.enum.ScreeningMode
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.domain.repository.PhoneRepository
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.chooloolib.domain.repository.RecentRepository
import com.chooloo.www.chooloolib.domain.util.Numbers
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Decides whether an incoming call rings. Everything is checked on the phone. */
class ScreenCall @Inject constructor(
    private val preferenceRepository: PreferenceRepository,
    private val phoneRepository: PhoneRepository,
    private val recentRepository: RecentRepository,
) {
    suspend operator fun invoke(
        number: String?,
        now: Long = System.currentTimeMillis(),
    ): ScreeningMode {
        val settings = preferenceRepository.settings.first()
        if (number.isNullOrBlank()) return settings.hiddenNumbers
        // Without access to contacts everybody looks like a stranger, so then nobody is treated as one.
        val isStranger = phoneRepository.isKnown(number) == false
        return when {
            isBlockedByPrefix(number, settings) && isStranger -> ScreeningMode.REJECT
            !isStranger || settings.strangers == ScreeningMode.RING -> ScreeningMode.RING
            settings.isRepeatedCallAllowed && calledRecently(number, now) -> ScreeningMode.RING
            else -> settings.strangers
        }
    }

    private fun isBlockedByPrefix(number: String, settings: Settings) =
        settings.blockedPrefixes.any { Numbers.hasPrefix(number, it) }

    private suspend fun calledRecently(number: String, now: Long): Boolean =
        recentRepository.recentsOfNumbers(listOf(number)).first()
            .any { now - it.dateMillis in 0..REPEAT_WINDOW_MILLIS }

    private companion object {
        const val REPEAT_WINDOW_MILLIS = 3 * 60 * 1000L
    }
}
