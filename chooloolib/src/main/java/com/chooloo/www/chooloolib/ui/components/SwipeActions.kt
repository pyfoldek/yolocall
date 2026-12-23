package com.chooloo.www.chooloolib.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Pull a row right or left to act on it; it always springs back into place. */
@Composable
fun SwipeActions(
    enabled: Boolean,
    rightIcon: ImageVector,
    leftIcon: ImageVector,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!enabled) return content()

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val offset = remember { Animatable(0f) }
    val threshold = with(LocalDensity.current) { 88.dp.toPx() }
    val direction by remember { derivedStateOf { offset.value.compareTo(0f) } }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (direction != 0) {
            Box(
                contentAlignment = if (direction > 0) {
                    AbsoluteAlignment.CenterLeft
                } else {
                    AbsoluteAlignment.CenterRight
                },
                modifier = Modifier
                    .matchParentSize()
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = Spacing.Large),
            ) {
                Icon(
                    imageVector = if (direction > 0) rightIcon else leftIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = offset.value }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offset.snapTo(
                                (offset.value + delta * RESISTANCE)
                                    .coerceIn(-threshold * LIMIT, threshold * LIMIT),
                            )
                        }
                    },
                    onDragStopped = {
                        val released = offset.value
                        if (released >= threshold || released <= -threshold) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (released > 0) onSwipeRight() else onSwipeLeft()
                        }
                        offset.animateTo(
                            0f,
                            spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
                        )
                    },
                ),
        ) {
            content()
        }
    }
}

private const val RESISTANCE = 0.7f
private const val LIMIT = 1.25f
