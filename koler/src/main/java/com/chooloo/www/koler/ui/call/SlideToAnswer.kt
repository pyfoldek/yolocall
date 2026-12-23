package com.chooloo.www.koler.ui.call

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Drag the handle right to answer, left to decline; a pocket can't press it by accident. */
@Composable
fun SlideToAnswer(onAccept: () -> Unit, onDecline: () -> Unit) {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    val hint = stringResource(R.string.slide_hint)
    val accept = stringResource(R.string.cd_accept_call)
    val decline = stringResource(R.string.cd_hangup_call)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .semantics {
                    contentDescription = hint
                    customActions = listOf(
                        CustomAccessibilityAction(accept) {
                            onAccept()
                            true
                        },
                        CustomAccessibilityAction(decline) {
                            onDecline()
                            true
                        },
                    )
                },
        ) {
            val reach = with(LocalDensity.current) { ((maxWidth - 96.dp) / 2).toPx() }
            Row(modifier = Modifier.padding(horizontal = Spacing.ExtraLarge)) {
                Icon(Icons.Rounded.CallEnd, null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.Call, null, tint = MaterialTheme.colorScheme.primary)
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .graphicsLayer { translationX = offset.value }
                    .size(80.dp)
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            scope.launch {
                                offset.snapTo((offset.value + delta).coerceIn(-reach, reach))
                            }
                        },
                        onDragStopped = {
                            when {
                                offset.value > reach * TRIGGER -> onAccept()
                                offset.value < -reach * TRIGGER -> onDecline()
                            }
                            offset.animateTo(0f, spring(Spring.DampingRatioMediumBouncy))
                        },
                    ),
            ) {
                Icon(Icons.Rounded.Call, null, modifier = Modifier.padding(24.dp))
            }
        }
    }
}

private const val TRIGGER = 0.7f
