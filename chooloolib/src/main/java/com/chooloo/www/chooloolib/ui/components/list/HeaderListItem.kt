package com.chooloo.www.chooloolib.ui.components.list

import com.chooloo.www.chooloolib.ui.neo.Design
import com.chooloo.www.chooloolib.ui.neo.Wide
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
        color = Design.pick(MaterialTheme.colorScheme.onBackground) { primary },
        fontFamily = if (Design.material) null else Wide,
        fontWeight = if (Design.material) FontWeight.Medium else FontWeight.Bold,
        style = if (Design.material) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelMedium,
        modifier = modifier.padding(
            start = Spacing.Medium,
            top = Spacing.Small,
            bottom = Spacing.Small,
        ),
    )
}
