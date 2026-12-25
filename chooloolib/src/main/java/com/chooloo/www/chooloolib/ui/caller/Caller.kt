package com.chooloo.www.chooloolib.ui.caller

import android.provider.ContactsContract.CommonDataKinds.Phone as PhoneContract
import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.chooloo.www.chooloolib.ui.neo.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.model.Phone
import com.chooloo.www.chooloolib.domain.model.Recent
import com.chooloo.www.chooloolib.ui.common.LoadingState
import com.chooloo.www.chooloolib.ui.components.ActionTile
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.components.Empty
import com.chooloo.www.chooloolib.ui.components.Group
import com.chooloo.www.chooloolib.ui.components.GroupRow
import com.chooloo.www.chooloolib.ui.components.GroupSwitch
import com.chooloo.www.chooloolib.ui.components.Loading
import com.chooloo.www.chooloolib.ui.components.TextDialog
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.recents.RecentTypeIcon
import com.chooloo.www.chooloolib.ui.theme.Layout
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing

@Composable
fun Caller(
    state: CallerViewModel.UiState,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onWhatsapp: (String) -> Unit,
    onEmail: (String) -> Unit,
    onCopy: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleBlocked: () -> Unit,
    onNoteChange: (String) -> Unit,
    onToggleUntraced: () -> Unit,
    onEdit: (Long) -> Unit,
    onAddContact: (String?) -> Unit,
    onDelete: () -> Unit,
) {
    when (state.loadingState) {
        LoadingState.LOADING -> return Loading()
        LoadingState.FAILED -> return Empty(titleRes = R.string.error_caller_not_found)
        LoadingState.SUCCESS -> Unit
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Header(state, onToggleFavorite, onCopy)
        Actions(state, onCall, onMessage, onWhatsapp, onEdit, onAddContact)
        if (state.history.isNotEmpty()) Stats(state.history)
        Options(state, onNoteChange, onToggleUntraced, onToggleBlocked, onDelete)
        if (state.details.phones.size > 1) {
            Section(R.string.phones) {
                state.details.phones.forEach { phone -> PhoneRow(phone, onCall, onMessage, onCopy) }
            }
        }
        if (state.details.emails.isNotEmpty()) {
            Section(R.string.emails) {
                state.details.emails.forEach { email ->
                    ListItem(
                        title = email,
                        containerColor = Color.Transparent,
                        onClick = { onEmail(email) },
                    )
                }
            }
        }
        if (state.history.isNotEmpty()) {
            History(state.history, onCall, onCopy)
        }
    }
}

@Composable
private fun Header(
    state: CallerViewModel.UiState,
    onToggleFavorite: () -> Unit,
    onCopy: (String) -> Unit,
) {
    val title = state.name ?: state.number ?: stringResource(R.string.caller_unknown)

    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Avatar(name = state.name, photoUri = state.contact?.photoUri, size = Sizes.AvatarLarge)
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            state.details.organization?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.name != null && state.hasNumber) {
                state.number?.let { NumberChip(it, state.details.phones, onCopy) }
            }
        }
        state.contact?.let { contact ->
            IconButton(onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    imageVector =
                        if (contact.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = stringResource(R.string.cd_favorite_star),
                    tint = if (contact.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun NumberChip(number: String, phones: List<Phone>, onCopy: (String) -> Unit) {
    val resources = LocalResources.current
    val typeLabel = phones.firstOrNull { it.number == number }
        ?.let { PhoneContract.getTypeLabel(resources, it.type, it.label).toString() }
    AssistChip(
        onClick = { onCopy(number) },
        label = { Text(listOfNotNull(number, typeLabel).joinToString(" · ")) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_number),
                modifier = Modifier.size(AssistChipDefaults.IconSize),
            )
        },
    )
}

@Composable
private fun Actions(
    state: CallerViewModel.UiState,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onWhatsapp: (String) -> Unit,
    onEdit: (Long) -> Unit,
    onAddContact: (String?) -> Unit,
) {
    val number = state.number?.takeIf { state.hasNumber }
    val contact = state.contact
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        number?.let {
            ActionTile(
                icon = Icons.Rounded.Call,
                label = stringResource(R.string.action_call),
                onClick = { onCall(it) },
                isHighlighted = true,
                modifier = Modifier.weight(1f),
            )
            ActionTile(
                icon = Icons.AutoMirrored.Rounded.Message,
                label = stringResource(R.string.action_message_short),
                onClick = { onMessage(it) },
                modifier = Modifier.weight(1f),
            )
        }
        state.details.whatsappNumber?.let {
            ActionTile(
                icon = Icons.AutoMirrored.Rounded.Chat,
                label = stringResource(R.string.type_label_whatsapp),
                onClick = { onWhatsapp(it) },
                modifier = Modifier.weight(1f),
            )
        }
        if (contact != null) {
            ActionTile(
                icon = Icons.Rounded.Edit,
                label = stringResource(R.string.action_edit_short),
                onClick = { onEdit(contact.id) },
                modifier = Modifier.weight(1f),
            )
        } else {
            ActionTile(
                icon = Icons.Rounded.PersonAdd,
                label = stringResource(R.string.action_save),
                onClick = { onAddContact(number) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Options(
    state: CallerViewModel.UiState,
    onNoteChange: (String) -> Unit,
    onToggleUntraced: () -> Unit,
    onToggleBlocked: () -> Unit,
    onDelete: () -> Unit,
) {
    var isNoteEditing by rememberSaveable { mutableStateOf(false) }
    if (!state.hasNumber && state.contact == null) return
    Group {
        if (state.hasNumber) {
            GroupRow(
                icon = Icons.AutoMirrored.Rounded.StickyNote2,
                title = stringResource(R.string.note),
                subtitle = state.extras.note.ifEmpty { stringResource(R.string.note_explain) },
                onClick = { isNoteEditing = true },
            )
            GroupSwitch(
                icon = Icons.Rounded.VisibilityOff,
                title = stringResource(R.string.untraced),
                subtitle = stringResource(R.string.untraced_explain),
                value = state.extras.isUntraced,
                onChange = { onToggleUntraced() },
            )
        }
        state.isBlocked?.let { isBlocked ->
            GroupRow(
                icon = Icons.Rounded.Block,
                title = stringResource(
                    if (isBlocked) R.string.action_unblock else R.string.action_block,
                ),
                onClick = onToggleBlocked,
            )
        }
        if (state.contact != null) {
            GroupRow(
                icon = Icons.Rounded.DeleteOutline,
                title = stringResource(R.string.action_delete),
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete,
            )
        }
    }
    if (isNoteEditing) {
        TextDialog(
            title = stringResource(R.string.note),
            hint = stringResource(R.string.note_hint),
            initial = state.extras.note,
            onSave = onNoteChange,
            onDismiss = { isNoteEditing = false },
        )
    }
}

/** How often and how long you talk, counted from the call log on the phone. */
@Composable
private fun Stats(history: List<Recent>) {
    val answered = history.filter { it.durationSeconds > 0 }
    val stats = listOf(
        history.size.toString() to R.string.stats_calls,
        DateUtils.formatElapsedTime(answered.sumOf { it.durationSeconds }) to R.string.stats_total,
        DateUtils.formatElapsedTime(answered.maxOfOrNull { it.durationSeconds } ?: 0) to
            R.string.stats_longest,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        stats.forEach { (value, labelRes) ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.weight(1f),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = Spacing.Small),
                ) {
                    Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneRow(
    phone: Phone,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val resources = LocalResources.current
    ListItem(
        title = phone.number,
        containerColor = Color.Transparent,
        subtitle = PhoneContract.getTypeLabel(resources, phone.type, phone.label).toString(),
        onClick = { onCall(phone.number) },
        onLongClick = { onCopy(phone.number) },
        endContainer = {
            IconButton(onClick = { onMessage(phone.number) }) {
                Icon(Icons.AutoMirrored.Rounded.Message, stringResource(R.string.action_message))
            }
        },
    )
}

@Composable
private fun History(history: List<Recent>, onCall: (String) -> Unit, onCopy: (String) -> Unit) {
    val context = LocalContext.current
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val visible = if (isExpanded) history else history.take(Layout.COLLAPSED_HISTORY_SIZE)

    Section(R.string.recent_calls) {
        visible.forEach { recent ->
            val time = DateUtils.formatDateTime(
                context,
                recent.dateMillis,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or
                    DateUtils.FORMAT_ABBREV_MONTH,
            )
            val duration =
                recent.durationSeconds.takeIf { it > 0 }?.let(DateUtils::formatElapsedTime)
            ListItem(
                minHeight = 56.dp,
                containerColor = Color.Transparent,
                title = listOfNotNull(time, duration).joinToString(" · "),
                onClick = { onCall(recent.number) },
                onLongClick = { onCopy(recent.number) },
                endContainer = {
                    RecentTypeIcon(type = recent.type, contentDescription = null)
                },
            )
        }
        if (history.size > Layout.COLLAPSED_HISTORY_SIZE) {
            TextButton(
                onClick = { isExpanded = !isExpanded },
                modifier = Modifier.padding(horizontal = Spacing.Small),
            ) {
                Text(stringResource(if (isExpanded) R.string.show_less else R.string.show_all))
            }
        }
    }
}

@Composable
private fun Section(@StringRes titleRes: Int, content: @Composable () -> Unit) {
    Group(title = stringResource(titleRes)) { content() }
}
