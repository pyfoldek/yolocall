package com.chooloo.www.koler.ui.call

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.components.BottomSheet
import com.chooloo.www.chooloolib.ui.components.DialpadNumber
import com.chooloo.www.chooloolib.ui.components.Group
import com.chooloo.www.chooloolib.ui.components.GroupRow
import com.chooloo.www.chooloolib.ui.components.Keypad
import com.chooloo.www.chooloolib.ui.components.TextDialog
import com.chooloo.www.chooloolib.ui.components.list.ItemList
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.components.list.RadioListItem
import com.chooloo.www.chooloolib.ui.dialpad.DialpadScreen
import com.chooloo.www.koler.domain.enum.CallCapability
import com.chooloo.www.koler.domain.enum.CallsState
import com.chooloo.www.koler.ui.call.CallViewModel.Sheet
import com.chooloo.www.koler.ui.common.CallLabels

@Composable
fun CallScreen(callViewModel: CallViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val uiState by callViewModel.uiState.collectAsStateWithLifecycle()
    val call = uiState.call
    val isLocked = rememberIsLocked()
    val isMasked = isLocked && uiState.settings.isCallerHiddenWhenLocked
    val caller = uiState.caller.takeUnless { isMasked }
    var isReplyEditing by rememberSaveable { mutableStateOf(false) }

    BottomSheet(
        visible = uiState.sheet == Sheet.ADD_CALL,
        skipPartiallyExpanded = true,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        // Suggestions would show contacts to whoever holds a locked phone.
        DialpadScreen(
            showsContacts = !isLocked && !uiState.settings.isAppLockEnabled,
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.KEYPAD,
        skipPartiallyExpanded = true,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        Column {
            DialpadNumber(number = uiState.keypadValue)
            Keypad(onKeyClick = callViewModel::onKeypadKeyClick)
        }
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.MANAGE,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        CallsList(
            items = uiState.calls,
            onHangupCallClick = callViewModel::onHangupCall,
            onSeparateCallClick = callViewModel::onSeparateCall,
            isMasked = isMasked,
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.AUDIO_ROUTE,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        ItemList(
            items = uiState.audio.supportedRoutes,
            key = { it.name },
            item = { route ->
                RadioListItem(
                    title = stringResource(CallLabels.labelRes(route)),
                    isSelected = route == uiState.audio.route,
                ) {
                    callViewModel.onAudioRouteSelected(route)
                }
            },
        )
    }

    BottomSheet(
        visible = uiState.callsState == CallsState.WAITING_FOR_ACCOUNT,
        onDismiss = callViewModel::onPhoneAccountDismiss,
    ) {
        ItemList(
            items = call?.phoneAccounts.orEmpty(),
            key = { it.id },
            item = { account ->
                ListItem(
                    title = account.label,
                    onClick = { callViewModel.onPhoneAccountSelected(account) },
                )
            },
        )
    }

    BottomSheet(
        visible = uiState.sheet == Sheet.REPLY,
        skipPartiallyExpanded = true,
        onDismiss = callViewModel::onSheetDismiss,
    ) {
        val replies = listOf(
            stringResource(R.string.reply_later),
            stringResource(R.string.reply_text_me),
            stringResource(R.string.reply_on_my_way),
        )
        Group(title = stringResource(R.string.call_reply)) {
            replies.forEach { reply ->
                ListItem(
                    title = reply,
                    containerColor = Color.Transparent,
                    onClick = { callViewModel.onReply(reply) },
                )
            }
            GroupRow(
                icon = Icons.Rounded.Edit,
                title = stringResource(R.string.call_reply_own),
                onClick = { isReplyEditing = true },
            )
        }
    }
    if (isReplyEditing) {
        TextDialog(
            title = stringResource(R.string.call_reply),
            hint = stringResource(R.string.call_reply_own),
            onSave = callViewModel::onReply,
            onDismiss = { isReplyEditing = false },
        )
    }

    CallContent(
        callerName = when {
            call == null -> stringResource(R.string.caller_unknown)
            isMasked -> stringResource(R.string.caller_masked)
            else -> CallLabels.title(call, context, caller)
        },
        status = callStatus(
            uiState.elapsedSeconds,
            call?.state?.let { stringResource(CallLabels.labelRes(it)) },
        ),
        avatarName = caller?.name?.takeUnless { call?.isConference == true },
        callerPhotoUri = caller?.photoUri,
        note = uiState.note?.takeUnless { isMasked || it.isBlank() },
        background = uiState.settings.callBackground,
        answerStyle = uiState.settings.answerStyle,
        canReply = call?.can(CallCapability.REPLY) == true,
        onReply = callViewModel::onReplyClick,
        callsState = uiState.callsState,
        actions = uiState.actions,
        onActionClick = callViewModel::onCallActionClick,
        onAccept = callViewModel::onAccept,
        onHangup = callViewModel::onHangup,
        onManage = callViewModel::onManage,
    )
}

/** Follows the keyguard, so a hidden name appears as soon as the owner unlocks the phone. */
@Composable
private fun rememberIsLocked(): Boolean {
    val context = LocalContext.current
    val keyguard = remember(context) { context.getSystemService(KeyguardManager::class.java) }
    var isLocked by remember { mutableStateOf(keyguard.isKeyguardLocked) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { isLocked = keyguard.isKeyguardLocked }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                isLocked = keyguard.isKeyguardLocked
            }
        }
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT).apply {
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { context.unregisterReceiver(receiver) }
    }
    return isLocked
}
