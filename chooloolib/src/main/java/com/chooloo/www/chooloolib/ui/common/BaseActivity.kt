package com.chooloo.www.chooloolib.ui.common

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.chooloolib.ui.theme.ChoolooTheme
import javax.inject.Inject

abstract class BaseActivity : ComponentActivity() {
    @Inject lateinit var preferenceRepository: PreferenceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val transparentBars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = transparentBars, navigationBarStyle = transparentBars)
        window.isNavigationBarContrastEnforced = false
        super.onCreate(savedInstanceState)
    }

    protected fun setChoolooContent(content: @Composable (Settings) -> Unit) {
        setContent {
            val settings by preferenceRepository.settings.collectAsStateWithLifecycle(
                initialValue = null,
            )
            settings?.let {
                val isSecure = it.isScreenSecure || it.isAppLockEnabled
                LaunchedEffect(isSecure) { setSecure(isSecure) }
                ChoolooTheme(settings = it) { content(it) }
            }
        }
    }

    private fun setSecure(isSecure: Boolean) {
        if (isSecure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
