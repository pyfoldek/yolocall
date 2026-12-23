package com.chooloo.www.chooloolib.domain.usecase

import com.chooloo.www.chooloolib.domain.repository.CallerExtrasRepository
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.chooloolib.domain.repository.RecentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Removes the calls that must not stay in the log: untraced ones and those past the kept period. */
class SweepHistory @Inject constructor(
    private val recentRepository: RecentRepository,
    private val preferenceRepository: PreferenceRepository,
    private val callerExtrasRepository: CallerExtrasRepository,
) {
    suspend operator fun invoke(now: Long = System.currentTimeMillis()) {
        callerExtrasRepository.pendingTraces().forEach { trace ->
            val deleted = recentRepository.deleteSince(trace.numberKey, trace.sinceMillis)
            if (deleted > 0 || now - trace.sinceMillis > DAY_MILLIS) {
                callerExtrasRepository.removePendingTrace(trace)
            }
        }
        preferenceRepository.settings.first().historyRetention.days?.let { days ->
            recentRepository.deleteOlderThan(now - days * DAY_MILLIS)
        }
    }

    private companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
