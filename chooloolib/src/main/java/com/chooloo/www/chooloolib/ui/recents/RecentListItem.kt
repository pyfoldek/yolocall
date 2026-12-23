package com.chooloo.www.chooloolib.ui.recents

import android.provider.ContactsContract.CommonDataKinds.Phone
import android.text.format.DateUtils
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.RecentType
import com.chooloo.www.chooloolib.domain.model.RecentGroup
import com.chooloo.www.chooloolib.ui.common.Labels
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.components.list.CallButton
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.theme.LocalLook

@Composable
fun RecentListItem(
    modifier: Modifier = Modifier,
    group: RecentGroup,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onCall: (String) -> Unit,
) {
    val context = LocalContext.current
    val recent = group.latest
    val typeLabel = recent.numberType?.let {
        Phone.getTypeLabel(LocalResources.current, it, recent.numberLabel).toString()
    }
    val subtitle = listOfNotNull(
        DateUtils.formatDateTime(context, recent.dateMillis, DateUtils.FORMAT_SHOW_TIME),
        group.recents.size.takeIf { it > 1 }?.let { "×$it" },
        typeLabel ?: recent.number.takeIf { recent.name != null && it.isNotEmpty() },
    ).joinToString(" · ")

    ListItem(
        modifier = modifier,
        subtitle = subtitle,
        title = recent.name
            ?: Labels.fallbackNameRes(recent.presentation)?.let { stringResource(it) }
            ?: recent.number.ifEmpty { stringResource(R.string.caller_unknown) },
        titleColor = if (recent.type == RecentType.MISSED) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        onClick = onClick,
        onLongClick = onLongClick,
        subtitleIcon = {
            RecentTypeIcon(
                type = recent.type,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        startContainer = {
            Avatar(name = recent.name, photoUri = recent.photoUri, size = LocalLook.current.avatar)
        },
        endContainer = recent.number.takeIf { it.isNotEmpty() }?.let { number ->
            { CallButton(onClick = { onCall(number) }) }
        },
    )
}
