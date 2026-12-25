package com.chooloo.www.chooloolib.ui.components

import com.chooloo.www.chooloolib.ui.neo.Design
import com.chooloo.www.chooloolib.ui.neo.slab
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** One choice out of a few: a track with labels and a pill that springs to the chosen one. */
@Composable
fun <T> Segments(
    values: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by animateFloatAsState(
        targetValue = values.indexOf(selected).toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "segment",
    )
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .slab(CircleShape, Design.pick(MaterialTheme.colorScheme.surfaceContainer) { surfaceContainerHigh })
            .padding(4.dp),
    ) {
        val cell = maxWidth / values.size
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = sign * position * cell.toPx() }
                .width(cell)
                .fillMaxHeight()
                .slab(CircleShape, Design.pick(MaterialTheme.colorScheme.primaryContainer) { primary }),
        )
        Row(modifier = Modifier.selectableGroup()) {
            values.forEach { value ->
                val isSelected = value == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(cell)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(value) }
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = label(value),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (isSelected) {
                            Design.pick(MaterialTheme.colorScheme.onPrimaryContainer) { onPrimary }
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
