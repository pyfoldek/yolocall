package com.chooloo.www.chooloolib.ui.dialpad

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.chooloo.www.chooloolib.ui.neo.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.ui.components.DialpadNumber
import com.chooloo.www.chooloolib.ui.components.Keypad
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.contacts.ContactListItem
import com.chooloo.www.chooloolib.ui.theme.LocalLook
import com.chooloo.www.chooloolib.ui.theme.Sizes

@Composable
fun Dialpad(
    modifier: Modifier = Modifier,
    value: String,
    isUntraced: Boolean,
    suggestions: List<Contact>,
    onCallClick: () -> Unit,
    onUntracedClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteLongClick: () -> Unit,
    onAddContactClick: (() -> Unit)?,
    onSuggestionClick: (Contact) -> Unit,
    onKeyClick: (key: Char) -> Unit,
    onKeyLongClick: ((key: Char) -> Unit)?,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val keyHeight = (maxHeight * 0.105f).coerceIn(44.dp, 80.dp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LazyColumn(
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(
                    LocalLook.current.gap,
                    Alignment.Bottom,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                items(suggestions, key = { it.id }) { contact ->
                    ContactListItem(
                        contact = contact,
                        onClick = { onSuggestionClick(contact) },
                        onLongClick = null,
                        onCall = { onSuggestionClick(contact) },
                        modifier = Modifier.animateItem(),
                    )
                }
                if (suggestions.isEmpty() && value.isNotEmpty() && onAddContactClick != null) {
                    item(key = "add") {
                        ListItem(
                            title = stringResource(R.string.add_contact),
                            onClick = onAddContactClick,
                            startContainer = { Icon(Icons.Rounded.PersonAdd, null) },
                        )
                    }
                }
            }
            DialpadNumber(number = value)
            if (isUntraced) {
                Text(
                    text = stringResource(R.string.untraced_call_hint),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                )
            }
            Keypad(
                keyHeight = keyHeight,
                onKeyClick = onKeyClick,
                onKeyLongClick = onKeyLongClick,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                BarButton(
                    icon = Icons.Rounded.VisibilityOff,
                    description = stringResource(R.string.cd_untraced_call),
                    isSelected = isUntraced,
                    onClick = onUntracedClick,
                    modifier = Modifier.width(Sizes.ButtonLarge),
                )
                BarButton(
                    icon = Icons.Rounded.Call,
                    description = stringResource(R.string.cd_call),
                    onClick = onCallClick,
                    container = MaterialTheme.colorScheme.primary,
                    content = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.weight(1f),
                )
                BarButton(
                    icon = Icons.AutoMirrored.Rounded.Backspace,
                    description = stringResource(R.string.cd_backspace),
                    onClick = onDeleteClick,
                    onLongClick = onDeleteLongClick,
                    modifier = Modifier.width(Sizes.ButtonLarge),
                )
            }
        }
    }
}

@Composable
private fun BarButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = if (isSelected) MaterialTheme.colorScheme.tertiary else container,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onTertiary else content,
        modifier = modifier.height(Sizes.ButtonLarge),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .semantics { selected = isSelected },
        ) {
            Icon(imageVector = icon, contentDescription = description)
        }
    }
}
