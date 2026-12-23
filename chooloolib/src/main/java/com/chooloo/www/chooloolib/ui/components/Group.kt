package com.chooloo.www.chooloolib.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.ui.components.list.HeaderListItem
import com.chooloo.www.chooloolib.ui.components.list.ListItem
import com.chooloo.www.chooloolib.ui.theme.LocalLook
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing

/** Related rows on one rounded card. */
@Composable
fun Group(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier) {
        title?.let { HeaderListItem(header = it) }
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(Spacing.ExtraSmall), content = content)
        }
    }
}

@Composable
fun GroupRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    ListItem(
        title = title,
        subtitle = subtitle,
        subtitleLines = 3,
        titleColor = tint ?: MaterialTheme.colorScheme.onSurface,
        containerColor = Color.Transparent,
        onClick = onClick,
        startContainer = { IconTile(icon) },
    )
}

@Composable
fun GroupSwitch(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    value: Boolean,
    onChange: (Boolean) -> Unit,
) {
    ListItem(
        title = title,
        subtitle = subtitle,
        subtitleLines = 4,
        containerColor = Color.Transparent,
        modifier = Modifier.toggleable(value, role = Role.Switch, onValueChange = onChange),
        startContainer = { IconTile(icon) },
        endContainer = { Switch(checked = value, onCheckedChange = null) },
    )
}

/** A question on its own line with the possible answers under it. */
@Composable
fun <T> GroupChoice(
    title: String,
    subtitle: String? = null,
    values: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column(
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Segments(
            values = values,
            selected = selected,
            label = label,
            onSelect = onSelect,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
fun IconTile(icon: ImageVector) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(Sizes.IconTile)
            .clip(RoundedCornerShape(LocalLook.current.corner * 0.6f))
            .background(MaterialTheme.colorScheme.primaryContainer),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
