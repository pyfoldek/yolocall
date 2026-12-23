package com.chooloo.www.chooloolib.ui.components.list

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.chooloo.www.chooloolib.ui.theme.Spacing

@Composable
fun HeaderListItem(modifier: Modifier = Modifier, header: String) {
    Text(
        text = header,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.titleSmall,
        modifier = modifier.padding(
            start = Spacing.Medium,
            top = Spacing.Small,
            bottom = Spacing.Small,
        ),
    )
}
