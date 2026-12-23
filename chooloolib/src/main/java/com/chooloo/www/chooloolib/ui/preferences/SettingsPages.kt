package com.chooloo.www.chooloolib.ui.preferences

import android.app.KeyguardManager
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.AnswerStyle
import com.chooloo.www.chooloolib.domain.enum.HistoryRetention
import com.chooloo.www.chooloolib.domain.enum.Page
import com.chooloo.www.chooloolib.domain.enum.ScreeningMode
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.ui.common.Labels
import com.chooloo.www.chooloolib.ui.common.rememberExternalActions
import com.chooloo.www.chooloolib.ui.components.ConfirmDialog
import com.chooloo.www.chooloolib.ui.components.Group
import com.chooloo.www.chooloolib.ui.components.GroupChoice
import com.chooloo.www.chooloolib.ui.components.GroupRow
import com.chooloo.www.chooloolib.ui.components.GroupSwitch
import com.chooloo.www.chooloolib.ui.components.IconTile
import com.chooloo.www.chooloolib.ui.components.TextDialog
import com.chooloo.www.chooloolib.ui.components.list.ListItem

private typealias Change = ((Settings) -> Settings) -> Unit

@Composable
internal fun PrivacySettings(
    settings: Settings,
    onChange: Change,
    onRetention: (HistoryRetention) -> Unit,
    onClearHistory: () -> Unit,
) {
    val context = LocalContext.current
    var pendingRetention by rememberSaveable { mutableStateOf<HistoryRetention?>(null) }
    var isClearing by rememberSaveable { mutableStateOf(false) }

    Group {
        GroupSwitch(
            icon = Icons.Rounded.Fingerprint,
            title = stringResource(R.string.privacy_lock),
            subtitle = stringResource(R.string.privacy_lock_explain),
            value = settings.isAppLockEnabled,
            onChange = { isOn ->
                val keyguard = context.getSystemService(KeyguardManager::class.java)
                if (isOn && !keyguard.isDeviceSecure) {
                    Toast.makeText(context, R.string.privacy_lock_unavailable, Toast.LENGTH_LONG)
                        .show()
                } else {
                    onChange { it.copy(isAppLockEnabled = isOn) }
                }
            },
        )
        GroupSwitch(
            icon = Icons.Rounded.VisibilityOff,
            title = stringResource(R.string.privacy_secure),
            subtitle = stringResource(R.string.privacy_secure_explain),
            value = settings.isScreenSecure,
            onChange = { isOn -> onChange { it.copy(isScreenSecure = isOn) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.Lock,
            title = stringResource(R.string.privacy_hide_caller),
            subtitle = stringResource(R.string.privacy_hide_caller_explain),
            value = settings.isCallerHiddenWhenLocked,
            onChange = { isOn -> onChange { it.copy(isCallerHiddenWhenLocked = isOn) } },
        )
    }
    Group(title = stringResource(R.string.privacy_history)) {
        GroupChoice(
            title = stringResource(R.string.privacy_retention),
            subtitle = stringResource(R.string.privacy_retention_explain),
            values = HistoryRetention.entries,
            selected = settings.historyRetention,
            label = {
                it.days?.let { days -> stringResource(R.string.retention_days, days) }
                    ?: stringResource(R.string.retention_forever)
            },
            onSelect = {
                if (it == HistoryRetention.FOREVER) onRetention(it) else pendingRetention = it
            },
        )
        GroupRow(
            icon = Icons.Rounded.DeleteSweep,
            title = stringResource(R.string.action_clear_recents),
            subtitle = stringResource(R.string.explain_clear_recents),
            onClick = { isClearing = true },
        )
    }
    Group {
        ListItem(
            title = stringResource(R.string.privacy_offline),
            subtitle = stringResource(R.string.privacy_offline_explain),
            subtitleLines = 5,
            containerColor = Color.Transparent,
            startContainer = { IconTile(Icons.Rounded.WifiOff) },
        )
    }

    pendingRetention?.let { retention ->
        ConfirmDialog(
            title = stringResource(R.string.privacy_retention),
            text = stringResource(R.string.confirm_retention, retention.days ?: 0),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { onRetention(retention) },
            onDismiss = { pendingRetention = null },
        )
    }
    if (isClearing) {
        ConfirmDialog(
            title = stringResource(R.string.action_clear_recents),
            text = stringResource(R.string.explain_clear_recents),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = onClearHistory,
            onDismiss = { isClearing = false },
        )
    }
}

@Composable
internal fun ShieldSettings(settings: Settings, onChange: Change) {
    val externalActions = rememberExternalActions()
    var isAdding by rememberSaveable { mutableStateOf(false) }

    Group {
        GroupChoice(
            title = stringResource(R.string.shield_strangers),
            subtitle = stringResource(R.string.shield_strangers_explain),
            values = ScreeningMode.entries,
            selected = settings.strangers,
            label = { screeningLabel(it) },
            onSelect = { mode -> onChange { it.copy(strangers = mode) } },
        )
        GroupChoice(
            title = stringResource(R.string.shield_hidden),
            values = ScreeningMode.entries,
            selected = settings.hiddenNumbers,
            label = { screeningLabel(it) },
            onSelect = { mode -> onChange { it.copy(hiddenNumbers = mode) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.Repeat,
            title = stringResource(R.string.shield_repeat),
            subtitle = stringResource(R.string.shield_repeat_explain),
            value = settings.isRepeatedCallAllowed,
            onChange = { isOn -> onChange { it.copy(isRepeatedCallAllowed = isOn) } },
        )
    }
    Group(title = stringResource(R.string.shield_prefixes)) {
        settings.blockedPrefixes.sorted().forEach { prefix ->
            ListItem(
                title = "$prefix…",
                containerColor = Color.Transparent,
                startContainer = { IconTile(Icons.Rounded.Dialpad) },
                endContainer = {
                    IconButton(
                        onClick = {
                            onChange { it.copy(blockedPrefixes = it.blockedPrefixes - prefix) }
                        },
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.action_delete))
                    }
                },
            )
        }
        GroupRow(
            icon = Icons.Rounded.Add,
            title = stringResource(R.string.shield_add_prefix),
            subtitle = stringResource(R.string.shield_add_prefix_explain),
            onClick = { isAdding = true },
        )
        GroupRow(
            icon = Icons.Rounded.Block,
            title = stringResource(R.string.pref_title_manage_blocked),
            onClick = externalActions::openManageBlockedNumbers,
        )
    }
    if (isAdding) {
        TextDialog(
            title = stringResource(R.string.shield_add_prefix),
            hint = "+7 495",
            keyboardType = KeyboardType.Phone,
            onSave = { text ->
                val prefix = text.trim()
                if (prefix.any(Char::isDigit)) {
                    onChange { it.copy(blockedPrefixes = it.blockedPrefixes + prefix) }
                }
            },
            onDismiss = { isAdding = false },
        )
    }
}

@Composable
private fun screeningLabel(mode: ScreeningMode): String = stringResource(
    when (mode) {
        ScreeningMode.RING -> R.string.screening_ring
        ScreeningMode.SILENCE -> R.string.screening_silence
        ScreeningMode.REJECT -> R.string.screening_reject
    },
)

@Composable
internal fun CallSettings(settings: Settings, onChange: Change) {
    Group {
        GroupChoice(
            title = stringResource(R.string.pref_title_default_page),
            values = Page.entries,
            selected = settings.defaultPage,
            label = { stringResource(Labels.titleRes(it)) },
            onSelect = { page -> onChange { it.copy(defaultPage = page) } },
        )
        GroupChoice(
            title = stringResource(R.string.calls_answer),
            values = AnswerStyle.entries,
            selected = settings.answerStyle,
            label = {
                stringResource(
                    when (it) {
                        AnswerStyle.BUTTONS -> R.string.answer_buttons
                        AnswerStyle.SLIDE -> R.string.answer_slide
                    },
                )
            },
            onSelect = { style -> onChange { it.copy(answerStyle = style) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.ScreenRotation,
            title = stringResource(R.string.calls_flip),
            subtitle = stringResource(R.string.calls_flip_explain),
            value = settings.isFlipToSilenceEnabled,
            onChange = { isOn -> onChange { it.copy(isFlipToSilenceEnabled = isOn) } },
        )
    }
    Group {
        GroupSwitch(
            icon = Icons.Rounded.Swipe,
            title = stringResource(R.string.calls_swipe),
            subtitle = stringResource(R.string.calls_swipe_explain),
            value = settings.areSwipeActionsEnabled,
            onChange = { isOn -> onChange { it.copy(areSwipeActionsEnabled = isOn) } },
        )
        GroupSwitch(
            icon = Icons.AutoMirrored.Rounded.ViewList,
            title = stringResource(R.string.pref_title_group_recents),
            value = settings.isGroupRecentsEnabled,
            onChange = { isOn -> onChange { it.copy(isGroupRecentsEnabled = isOn) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.MusicNote,
            title = stringResource(R.string.pref_title_dialpad_tones),
            value = settings.isDialpadTonesEnabled,
            onChange = { isOn -> onChange { it.copy(isDialpadTonesEnabled = isOn) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.Vibration,
            title = stringResource(R.string.pref_title_dialpad_vibrate),
            value = settings.isDialpadVibrateEnabled,
            onChange = { isOn -> onChange { it.copy(isDialpadVibrateEnabled = isOn) } },
        )
    }
}

@Composable
internal fun AboutSettings() {
    val context = LocalContext.current
    val externalActions = rememberExternalActions()
    val koler = stringResource(R.string.koler_url)
    val version = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    Group {
        ListItem(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.about_version, version),
            containerColor = Color.Transparent,
            startContainer = { IconTile(Icons.Rounded.Dialpad) },
        )
        GroupRow(
            icon = Icons.Rounded.Code,
            title = stringResource(R.string.about_koler),
            subtitle = stringResource(R.string.about_koler_explain),
            onClick = { externalActions.openUrl(koler) },
        )
    }
}
