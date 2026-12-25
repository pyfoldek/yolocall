package com.chooloo.www.chooloolib.ui.components

import com.chooloo.www.chooloolib.ui.neo.Design
import com.chooloo.www.chooloolib.ui.neo.outlined
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.theme.Sizes

@Composable
fun SearchField(
    text: String,
    isSearching: Boolean,
    @StringRes hintRes: Int,
    onOpen: () -> Unit,
    onTextChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val close = {
        focusManager.clearFocus()
        onClose()
    }
    BackHandler(enabled = isSearching, onBack = close)

    TextField(
        value = text,
        onValueChange = onTextChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = CircleShape,
        placeholder = { Text(stringResource(hintRes)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = if (isSearching) {
            {
                IconButton(onClick = close) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close_search))
                }
            }
        } else {
            null
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Design.pick(MaterialTheme.colorScheme.surfaceContainer) { surfaceContainerHigh },
            unfocusedContainerColor = Design.pick(MaterialTheme.colorScheme.surfaceContainer) { surfaceContainerHigh },
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(Sizes.Bar)
            .outlined(CircleShape)
            .onFocusChanged { if (it.isFocused) onOpen() },
    )
}
