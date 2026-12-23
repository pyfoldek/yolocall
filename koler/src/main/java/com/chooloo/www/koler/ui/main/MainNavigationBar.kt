package com.chooloo.www.koler.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing
import com.chooloo.www.chooloolib.ui.theme.softShadow
import com.chooloo.www.koler.ui.main.MainViewModel.Tab

/** The keypad button over the floating bar with the three tabs. */
@Composable
fun MainNavigationBar(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    onDialpadClick: () -> Unit,
    onAddContactClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.padding(horizontal = 12.dp, vertical = Spacing.Small),
    ) {
        if (selectedTab != Tab.SETTINGS) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                modifier = Modifier.padding(end = Spacing.ExtraSmall),
            ) {
                if (selectedTab == Tab.CONTACTS) {
                    Fab(
                        icon = Icons.Rounded.PersonAdd,
                        label = stringResource(R.string.cd_add_contact),
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        content = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onAddContactClick,
                    )
                }
                Fab(
                    icon = Icons.Rounded.Dialpad,
                    label = stringResource(R.string.cd_dialpad),
                    container = MaterialTheme.colorScheme.primary,
                    content = MaterialTheme.colorScheme.onPrimary,
                    onClick = onDialpadClick,
                )
            }
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .softShadow()
                .fillMaxWidth()
                .height(Sizes.NavigationBar),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
                modifier = Modifier
                    .padding(6.dp)
                    .selectableGroup(),
            ) {
                Tab.entries.forEach { tab ->
                    TabItem(
                        icon = when (tab) {
                            Tab.RECENTS -> Icons.Rounded.History
                            Tab.CONTACTS -> Icons.Rounded.Person
                            Tab.SETTINGS -> Icons.Rounded.Settings
                        },
                        label = stringResource(titleRes(tab)),
                        isSelected = tab == selectedTab,
                        onClick = { onTabSelected(tab) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

internal fun titleRes(tab: Tab): Int = when (tab) {
    Tab.RECENTS -> R.string.recents
    Tab.CONTACTS -> R.string.contacts
    Tab.SETTINGS -> R.string.settings
}

@Composable
private fun Fab(
    icon: ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
        modifier = Modifier
            .softShadow(MaterialTheme.shapes.large)
            .size(Sizes.Fab),
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.padding(20.dp))
    }
}

@Composable
private fun TabItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val container by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        label = "tabContainer",
    )
    val content by animateColorAsState(
        if (isSelected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "tabContent",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .background(container)
            .selectable(isSelected, role = Role.Tab, onClick = onClick),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(26.dp))
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
