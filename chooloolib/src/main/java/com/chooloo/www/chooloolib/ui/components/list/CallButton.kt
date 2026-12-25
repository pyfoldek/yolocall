package com.chooloo.www.chooloolib.ui.components.list

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import com.chooloo.www.chooloolib.ui.neo.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.R

@Composable
fun CallButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.size(48.dp),
    ) {
        Icon(Icons.Rounded.Call, stringResource(R.string.cd_call))
    }
}
