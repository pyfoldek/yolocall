package com.chooloo.www.chooloolib.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.chooloo.www.chooloolib.domain.model.Settings

@Composable
fun ChoolooTheme(settings: Settings = Settings(), content: @Composable () -> Unit) {
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    // A new wallpaper arrives as a new configuration, so it has to rebuild the palette too.
    val configuration = LocalConfiguration.current
    val colorScheme = remember(settings.accent, isDark, settings.isAmoled, configuration, context) {
        paletteOf(context, settings.accent, isDark, settings.isAmoled)
    }
    val look = remember(settings.density, settings.corners, settings.avatarShape) {
        lookOf(settings)
    }
    val shapes = remember(look.corner) { shapesOf(look.corner) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLook provides look) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChoolooTypography,
            shapes = shapes,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                content = content,
            )
        }
    }
}
