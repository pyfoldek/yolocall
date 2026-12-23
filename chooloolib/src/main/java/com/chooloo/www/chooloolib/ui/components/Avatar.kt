package com.chooloo.www.chooloolib.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.chooloo.www.chooloolib.ui.theme.Layout
import com.chooloo.www.chooloolib.ui.theme.LocalLook

@Composable
fun Avatar(
    name: String?,
    photoUri: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = LocalLook.current.avatarShape,
) {
    val initial = name?.firstOrNull(Char::isLetter)?.uppercaseChar()
    val colors = MaterialTheme.colorScheme
    // The same person always gets the same one of the three container colours.
    val (container, content) = when (name?.hashCode()?.mod(3)) {
        1 -> colors.secondaryContainer to colors.onSecondaryContainer
        2 -> colors.tertiaryContainer to colors.onTertiaryContainer
        else -> colors.primaryContainer to colors.onPrimaryContainer
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(container),
    ) {
        if (initial != null) {
            Text(
                text = initial.toString(),
                color = content,
                style = MaterialTheme.typography.titleLarge,
                fontSize = with(LocalDensity.current) {
                    (size * Layout.AVATAR_CONTENT_RATIO).toSp()
                },
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(size * Layout.AVATAR_CONTENT_RATIO * 1.2f),
            )
        }
        photoUri?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
