package com.chooloo.www.chooloolib.ui.contacts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.components.list.CallButton
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.theme.LocalLook

@Composable
fun ContactListItem(
    contact: Contact,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onCall: ((String) -> Unit)? = null,
) {
    ListItem(
        modifier = modifier,
        subtitle = contact.number,
        title = contact.name ?: stringResource(id = R.string.contact_unknown_name),
        onClick = onClick,
        onLongClick = onLongClick,
        startContainer = {
            Avatar(
                name = contact.name,
                photoUri = contact.photoUri,
                size = LocalLook.current.avatar,
            )
        },
        endContainer = contact.number?.let { number ->
            onCall?.let { call -> { CallButton(onClick = { call(number) }) } }
        },
    )
}
