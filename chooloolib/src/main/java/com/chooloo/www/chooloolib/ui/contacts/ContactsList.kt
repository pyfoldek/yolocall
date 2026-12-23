package com.chooloo.www.chooloolib.ui.contacts

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.ui.common.LoadingState
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.components.SwipeActions
import com.chooloo.www.chooloolib.ui.components.list.ItemList
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing

@Composable
fun ContactsList(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    items: List<Contact>,
    withFavorites: Boolean = false,
    areSwipeActionsEnabled: Boolean = false,
    onItemClick: (Contact) -> Unit,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    loadingState: LoadingState,
) {
    val favorites = remember(items, withFavorites) {
        if (withFavorites) items.filter { it.isFavorite } else emptyList()
    }

    ItemList(
        items = items,
        modifier = modifier,
        contentPadding = contentPadding,
        loadingState = loadingState,
        key = { it.id.toString() },
        loadingTitle = R.string.loading_contacts,
        emptyTitle = R.string.no_results_contacts,
        emptyIcon = Icons.Rounded.Person,
        header = CONTACT_HEADER,
        topItem = favorites.takeIf { it.isNotEmpty() }?.let {
            { Favorites(it, onItemClick, onCall) }
        },
        item = { contact ->
            SwipeActions(
                enabled = areSwipeActionsEnabled && contact.number != null,
                rightIcon = Icons.Rounded.Call,
                leftIcon = Icons.AutoMirrored.Rounded.Message,
                onSwipeRight = { contact.number?.let(onCall) },
                onSwipeLeft = { contact.number?.let(onMessage) },
            ) {
                ContactListItem(
                    contact = contact,
                    onClick = { onItemClick(contact) },
                    onLongClick = null,
                    onCall = onCall,
                )
            }
        },
    )
}

private val CONTACT_HEADER: (Contact) -> String = {
    it.name?.firstOrNull()?.uppercase() ?: "#"
}

/** Tap opens the card, a long press calls right away. */
@Composable
private fun Favorites(
    contacts: List<Contact>,
    onClick: (Contact) -> Unit,
    onCall: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        items(contacts, key = { it.id }) { contact ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(MaterialTheme.shapes.large)
                    .combinedClickable(
                        role = Role.Button,
                        onLongClickLabel = stringResource(R.string.cd_call),
                        onLongClick = { contact.number?.let(onCall) },
                        onClick = { onClick(contact) },
                    )
                    .padding(Spacing.Small)
                    .width(Sizes.AvatarFavorite),
            ) {
                Avatar(
                    name = contact.name,
                    photoUri = contact.photoUri,
                    size = Sizes.AvatarFavorite,
                )
                Text(
                    text = contact.name?.substringBefore(' ').orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
