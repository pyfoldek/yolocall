package com.chooloo.www.chooloolib.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import com.chooloo.www.chooloolib.ui.neo.Design
import com.chooloo.www.chooloolib.ui.neo.scheme
import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import com.chooloo.www.chooloolib.domain.enum.Accent

fun paletteOf(
    context: Context,
    accent: Accent,
    isDark: Boolean,
    isAmoled: Boolean,
): ColorScheme {
    if (Design.material) {
        val calm = when {
            accent == Accent.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

            accent == Accent.SYSTEM -> seeded(Accent.VIOLET, isDark)

            else -> seeded(accent, isDark)
        }
        return if (isDark && isAmoled) calm.onBlack() else calm
    }
    val seed = when {
        accent == Accent.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            (if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)).primary

        accent == Accent.SYSTEM -> swatchOf(Accent.VIOLET)

        else -> swatchOf(accent)
    }
    return scheme(seed, isDark, isAmoled)
}

/** The colour that stands for [accent] in the picker. */
fun swatchOf(accent: Accent): Color = tone(accent.hue, accent.chroma, 65f)

private fun seeded(accent: Accent, isDark: Boolean): ColorScheme {
    fun primary(tone: Int) = tone(accent.hue, accent.chroma, tone.toFloat())
    fun secondary(tone: Int) = tone(accent.hue, accent.chroma / 3, tone.toFloat())
    fun tertiary(tone: Int) = tone((accent.hue + 60) % 360, accent.chroma / 2, tone.toFloat())
    fun neutral(tone: Int) = tone(accent.hue, minOf(accent.chroma, 8f), tone.toFloat())
    fun variant(tone: Int) = tone(accent.hue, minOf(accent.chroma, 10f), tone.toFloat())
    return if (isDark) {
        darkColorScheme(
            primary = primary(80),
            onPrimary = primary(20),
            primaryContainer = primary(30),
            onPrimaryContainer = primary(90),
            inversePrimary = primary(40),
            secondary = secondary(80),
            onSecondary = secondary(20),
            secondaryContainer = secondary(30),
            onSecondaryContainer = secondary(90),
            tertiary = tertiary(80),
            onTertiary = tertiary(20),
            tertiaryContainer = tertiary(30),
            onTertiaryContainer = tertiary(90),
            background = neutral(6),
            onBackground = neutral(90),
            surface = neutral(6),
            onSurface = neutral(90),
            surfaceVariant = variant(30),
            onSurfaceVariant = variant(80),
            surfaceTint = primary(80),
            inverseSurface = neutral(90),
            inverseOnSurface = neutral(20),
            outline = variant(60),
            outlineVariant = variant(30),
            surfaceBright = neutral(24),
            surfaceDim = neutral(6),
            surfaceContainerLowest = neutral(4),
            surfaceContainerLow = neutral(10),
            surfaceContainer = neutral(13),
            surfaceContainerHigh = neutral(17),
            surfaceContainerHighest = neutral(22),
        )
    } else {
        lightColorScheme(
            primary = primary(40),
            onPrimary = primary(100),
            primaryContainer = primary(90),
            onPrimaryContainer = primary(10),
            inversePrimary = primary(80),
            secondary = secondary(40),
            onSecondary = secondary(100),
            secondaryContainer = secondary(90),
            onSecondaryContainer = secondary(10),
            tertiary = tertiary(40),
            onTertiary = tertiary(100),
            tertiaryContainer = tertiary(90),
            onTertiaryContainer = tertiary(10),
            background = neutral(98),
            onBackground = neutral(10),
            surface = neutral(98),
            onSurface = neutral(10),
            surfaceVariant = variant(90),
            onSurfaceVariant = variant(30),
            surfaceTint = primary(40),
            inverseSurface = neutral(20),
            inverseOnSurface = neutral(95),
            outline = variant(50),
            outlineVariant = variant(80),
            surfaceBright = neutral(98),
            surfaceDim = neutral(87),
            surfaceContainerLowest = neutral(100),
            surfaceContainerLow = neutral(96),
            surfaceContainer = neutral(94),
            surfaceContainerHigh = neutral(92),
            surfaceContainerHighest = neutral(90),
        )
    }
}

private fun ColorScheme.onBlack() = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = surfaceContainerLowest,
    surfaceContainer = surfaceContainerLow,
    surfaceContainerHigh = surfaceContainer,
    surfaceContainerHighest = surfaceContainerHigh,
)

private fun tone(hue: Float, chroma: Float, tone: Float) =
    Color(ColorUtils.M3HCTToColor(hue, chroma, tone))
