package com.chooloo.www.chooloolib.ui.preferences

import androidx.compose.ui.platform.LocalContext
import com.chooloo.www.chooloolib.ui.neo.Design
import com.chooloo.www.chooloolib.ui.neo.slab
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.Accent
import com.chooloo.www.chooloolib.domain.enum.AvatarShape
import com.chooloo.www.chooloolib.domain.enum.CallBackground
import com.chooloo.www.chooloolib.domain.enum.Corners
import com.chooloo.www.chooloolib.domain.enum.Density
import com.chooloo.www.chooloolib.domain.enum.ThemeMode
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.ui.common.Labels
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.components.Group
import com.chooloo.www.chooloolib.ui.components.GroupChoice
import com.chooloo.www.chooloolib.ui.components.GroupSwitch
import com.chooloo.www.chooloolib.ui.contacts.ContactListItem
import com.chooloo.www.chooloolib.ui.theme.LocalLook
import com.chooloo.www.chooloolib.ui.theme.shapeOf
import com.chooloo.www.chooloolib.ui.theme.swatchOf

@Composable
internal fun LookSettings(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val context = LocalContext.current
    Preview()
    Group(title = stringResource(R.string.look_color)) {
        GroupChoice(
            title = stringResource(R.string.look_design),
            values = listOf(false, true),
            selected = Design.material,
            label = { isMaterial -> if (isMaterial) "Material" else stringResource(R.string.look_design_new) },
            onSelect = { isMaterial -> Design.choose(context, isMaterial) },
        )
        Accents(settings.accent) { accent -> onChange { it.copy(accent = accent) } }
        GroupChoice(
            title = stringResource(R.string.pref_title_theme_mode),
            values = ThemeMode.entries,
            selected = settings.themeMode,
            label = { stringResource(Labels.titleRes(it)) },
            onSelect = { mode -> onChange { it.copy(themeMode = mode) } },
        )
        GroupSwitch(
            icon = Icons.Rounded.DarkMode,
            title = stringResource(R.string.look_amoled),
            subtitle = stringResource(R.string.look_amoled_explain),
            value = settings.isAmoled,
            onChange = { isOn -> onChange { it.copy(isAmoled = isOn) } },
        )
    }
    Group(title = stringResource(R.string.look_shape)) {
        GroupChoice(
            title = stringResource(R.string.look_density),
            values = Density.entries,
            selected = settings.density,
            label = {
                stringResource(
                    when (it) {
                        Density.COMPACT -> R.string.density_compact
                        Density.NORMAL -> R.string.density_normal
                        Density.LARGE -> R.string.density_large
                    },
                )
            },
            onSelect = { density -> onChange { it.copy(density = density) } },
        )
        GroupChoice(
            title = stringResource(R.string.look_corners),
            values = Corners.entries,
            selected = settings.corners,
            label = {
                stringResource(
                    when (it) {
                        Corners.SOFT -> R.string.corners_soft
                        Corners.ROUND -> R.string.corners_round
                        Corners.MAX -> R.string.corners_max
                    },
                )
            },
            onSelect = { corners -> onChange { it.copy(corners = corners) } },
        )
        AvatarShapes(settings.avatarShape) { shape -> onChange { it.copy(avatarShape = shape) } }
    }
    Group(title = stringResource(R.string.look_call_screen)) {
        GroupChoice(
            title = stringResource(R.string.look_call_background),
            values = CallBackground.entries,
            selected = settings.callBackground,
            label = {
                stringResource(
                    when (it) {
                        CallBackground.GRADIENT -> R.string.call_background_gradient
                        CallBackground.PHOTO -> R.string.call_background_photo
                        CallBackground.PLAIN -> R.string.call_background_plain
                    },
                )
            },
            onSelect = { background -> onChange { it.copy(callBackground = background) } },
        )
    }
}

/** Two rows drawn with the current look, so every change is visible at once. */
@Composable
private fun Preview() {
    Column(verticalArrangement = Arrangement.spacedBy(LocalLook.current.gap)) {
        listOf(
            stringResource(R.string.preview_first) to "+7 900 000-00-01",
            stringResource(R.string.preview_second) to "+7 900 000-00-02",
        ).forEach { (name, number) ->
            ContactListItem(
                contact = Contact(id = 0, name = name, number = number),
                onClick = {},
                onLongClick = null,
                onCall = {},
            )
        }
    }
}

@Composable
private fun Accents(selected: Accent, onSelect: (Accent) -> Unit) {
    val hasWallpaperColors = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
    ) {
        Accent.entries.filter { hasWallpaperColors || it != Accent.SYSTEM }.forEach { accent ->
            val isSelected = accent == selected
            val name = stringResource(titleRes(accent))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .slab(if (isSelected) MaterialTheme.shapes.medium else CircleShape, if (accent == Accent.SYSTEM) {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        } else {
                            swatchOf(accent)
                        })
                    .selectable(isSelected, role = Role.RadioButton) { onSelect(accent) }
                    .semantics { contentDescription = name },
            ) {
                when {
                    isSelected -> Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (accent == Accent.SYSTEM) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            Color.Black
                        },
                    )

                    accent == Accent.SYSTEM -> Icon(Icons.Rounded.Wallpaper, null)
                }
            }
        }
    }
}

private fun titleRes(accent: Accent): Int = when (accent) {
    Accent.SYSTEM -> R.string.accent_system
    Accent.VIOLET -> R.string.accent_violet
    Accent.BLUE -> R.string.accent_blue
    Accent.TEAL -> R.string.accent_teal
    Accent.GREEN -> R.string.accent_green
    Accent.YELLOW -> R.string.accent_yellow
    Accent.ORANGE -> R.string.accent_orange
    Accent.RED -> R.string.accent_red
    Accent.PINK -> R.string.accent_pink
    Accent.MONO -> R.string.accent_mono
}

@Composable
private fun AvatarShapes(selected: AvatarShape, onSelect: (AvatarShape) -> Unit) {
    Column(modifier = Modifier.padding(12.dp)) {
        Text(stringResource(R.string.look_avatar), style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            AvatarShape.entries.forEach { shape ->
                val isSelected = shape == selected
                val name = stringResource(
                    when (shape) {
                        AvatarShape.CIRCLE -> R.string.avatar_circle
                        AvatarShape.SQUIRCLE -> R.string.avatar_squircle
                        AvatarShape.COOKIE -> R.string.avatar_cookie
                        AvatarShape.FLOWER -> R.string.avatar_flower
                    },
                )
                val ring = animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "ring",
                ).value
                Box(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.large)
                        .border(3.dp, ring, MaterialTheme.shapes.large)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(shape) }
                        .semantics { contentDescription = name }
                        .padding(8.dp),
                ) {
                    Avatar(name = "Yo", photoUri = null, size = 56.dp, shape = shapeOf(shape))
                }
            }
        }
    }
}
