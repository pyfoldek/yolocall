package com.chooloo.www.chooloolib.domain.model

import com.chooloo.www.chooloolib.domain.enum.Accent
import com.chooloo.www.chooloolib.domain.enum.AnswerStyle
import com.chooloo.www.chooloolib.domain.enum.AvatarShape
import com.chooloo.www.chooloolib.domain.enum.CallBackground
import com.chooloo.www.chooloolib.domain.enum.Corners
import com.chooloo.www.chooloolib.domain.enum.Density
import com.chooloo.www.chooloolib.domain.enum.HistoryRetention
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ScreeningMode
import com.chooloo.www.chooloolib.domain.enum.ThemeMode

data class Settings(
    val defaultPage: Page = Page.RECENTS,
    val isGroupRecentsEnabled: Boolean = true,
    val isDialpadTonesEnabled: Boolean = true,
    val isDialpadVibrateEnabled: Boolean = true,
    val areSwipeActionsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: Accent = Accent.SYSTEM,
    val isAmoled: Boolean = false,
    val density: Density = Density.NORMAL,
    val corners: Corners = Corners.ROUND,
    val avatarShape: AvatarShape = AvatarShape.CIRCLE,
    val callBackground: CallBackground = CallBackground.GRADIENT,
    val answerStyle: AnswerStyle = AnswerStyle.BUTTONS,
    val isFlipToSilenceEnabled: Boolean = false,
    val isAppLockEnabled: Boolean = false,
    val isScreenSecure: Boolean = false,
    val isCallerHiddenWhenLocked: Boolean = false,
    val historyRetention: HistoryRetention = HistoryRetention.FOREVER,
    val strangers: ScreeningMode = ScreeningMode.RING,
    val hiddenNumbers: ScreeningMode = ScreeningMode.RING,
    val isRepeatedCallAllowed: Boolean = true,
    val blockedPrefixes: Set<String> = emptySet(),
)
