package com.chooloo.www.koler.ui.call

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.ui.components.ActionTile
import com.chooloo.www.chooloolib.ui.theme.Layout
import com.chooloo.www.chooloolib.ui.theme.Sizes

@Composable
fun CallActions(
    actions: List<CallAction>,
    onActionClick: (CallActionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        actions.chunked(Layout.CALL_ACTIONS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { action ->
                    ActionTile(
                        icon = action.type.icon,
                        label = stringResource(action.type.labelRes),
                        onClick = { onActionClick(action.type) },
                        isHighlighted = action.isActive,
                        enabled = action.isEnabled,
                        height = Sizes.CallTile,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
