package com.chooloo.www.chooloolib.ui.recents

import android.Manifest
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.RecentType
import com.chooloo.www.chooloolib.domain.model.RecentGroup
import com.chooloo.www.chooloolib.ui.components.Permissioned
import com.chooloo.www.chooloolib.ui.components.Segments
import com.chooloo.www.chooloolib.ui.theme.Spacing

private enum class RecentsFilter(val titleRes: Int) {
    ALL(R.string.recents_filter_all),
    MISSED(R.string.recents_filter_missed),
    STRANGERS(R.string.recents_filter_strangers),
}

@Composable
fun RecentsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    filter: String,
    areSwipeActionsEnabled: Boolean = false,
    onItemClick: (RecentGroup) -> Unit,
    onItemLongClick: ((RecentGroup) -> Unit)? = null,
    onCall: (String) -> Unit,
    onMessage: (String) -> Unit,
    viewModel: RecentsViewModel = hiltViewModel(),
) {
    Permissioned(
        permissions = listOf(Manifest.permission.READ_CALL_LOG),
        optionalPermissions = listOf(Manifest.permission.WRITE_CALL_LOG),
        rationaleRes = R.string.permission_rationale_call_log,
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val isGroupRecentsEnabled by viewModel.isGroupRecentsEnabled.collectAsStateWithLifecycle()
        var kind by rememberSaveable { mutableStateOf(RecentsFilter.ALL) }
        val items = remember(uiState.items, kind) {
            when (kind) {
                RecentsFilter.ALL -> uiState.items
                RecentsFilter.MISSED -> uiState.items.filter { it.type == RecentType.MISSED }
                RecentsFilter.STRANGERS -> uiState.items.filter { it.name == null }
            }
        }

        LaunchedEffect(key1 = filter) {
            viewModel.onFilterChanged(filter)
        }

        Column(modifier = modifier) {
            Segments(
                values = RecentsFilter.entries,
                selected = kind,
                label = { stringResource(it.titleRes) },
                onSelect = { kind = it },
                modifier = Modifier.padding(bottom = Spacing.ExtraSmall),
            )
            RecentsList(
                contentPadding = contentPadding,
                items = items,
                groupSimilar = isGroupRecentsEnabled && filter.isEmpty(),
                areSwipeActionsEnabled = areSwipeActionsEnabled,
                onItemClick = onItemClick,
                onItemLongClick = onItemLongClick,
                onCall = onCall,
                onMessage = onMessage,
                loadingState = uiState.loadingState,
            )
        }
    }
}
