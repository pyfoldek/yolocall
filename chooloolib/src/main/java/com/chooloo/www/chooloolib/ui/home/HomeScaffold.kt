package com.chooloo.www.chooloolib.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.chooloo.www.chooloolib.ui.components.ScreenTopBar
import com.chooloo.www.chooloolib.ui.components.SearchField
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing

/** Lists scroll under the floating [bottomBar]; a screen without a [title] draws its own top. */
@Composable
fun HomeScaffold(
    title: String?,
    isSearching: Boolean,
    searchText: String,
    @StringRes searchHintRes: Int,
    onSearchOpen: () -> Unit,
    onSearchTextChange: (String) -> Unit,
    onSearchClose: () -> Unit,
    bottomBar: @Composable BoxScope.() -> Unit,
    content: @Composable ColumnScope.(listPadding: PaddingValues) -> Unit,
) {
    val bottomInset = WindowInsets.navigationBars.union(WindowInsets.ime)
        .asPaddingValues().calculateBottomPadding()
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                    ),
                )
                .padding(horizontal = Spacing.Page),
        ) {
            title?.let {
                ScreenTopBar(title = it)
                SearchField(
                    text = searchText,
                    isSearching = isSearching,
                    hintRes = searchHintRes,
                    onOpen = onSearchOpen,
                    onTextChange = onSearchTextChange,
                    onClose = onSearchClose,
                    modifier = Modifier.padding(bottom = Spacing.Small),
                )
            }
            content(
                PaddingValues(
                    bottom = bottomInset + Sizes.NavigationBar + Sizes.Fab + Spacing.Large,
                ),
            )
        }
        BottomFade(modifier = Modifier.align(Alignment.BottomCenter))
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            content = bottomBar,
        )
    }
}

/** Lets a list dissolve under the floating bar and the system buttons. */
@Composable
private fun BottomFade(modifier: Modifier = Modifier) {
    val background = MaterialTheme.colorScheme.background
    val inset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(inset + Sizes.NavigationBar + Spacing.Large)
            .background(
                Brush.verticalGradient(
                    0f to background.copy(alpha = 0f),
                    0.5f to background.copy(alpha = 0.9f),
                    1f to background,
                ),
            ),
    )
}
