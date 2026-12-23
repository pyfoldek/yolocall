package com.chooloo.www.chooloolib.domain.repository

import com.chooloo.www.chooloolib.domain.model.Settings
import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {
    val settings: Flow<Settings>

    suspend fun update(change: (Settings) -> Settings)
}
