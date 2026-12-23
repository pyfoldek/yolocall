package com.chooloo.www.koler.ui.main

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.ui.caller.CallerScreen
import com.chooloo.www.chooloolib.ui.caller.CallerTarget
import com.chooloo.www.chooloolib.ui.common.rememberExternalActions
import com.chooloo.www.chooloolib.ui.components.BottomSheet
import com.chooloo.www.chooloolib.ui.components.MessageToast
import com.chooloo.www.chooloolib.ui.contacts.ContactsScreen
import com.chooloo.www.chooloolib.ui.dialpad.DialpadScreen
import com.chooloo.www.chooloolib.ui.home.HomeScaffold
import com.chooloo.www.chooloolib.ui.preferences.SettingsScreen
import com.chooloo.www.chooloolib.ui.recents.RecentsScreen
import com.chooloo.www.chooloolib.ui.theme.Spacing
import com.chooloo.www.koler.ui.call.CallActivity
import com.chooloo.www.koler.ui.main.MainViewModel.Tab

@Composable
fun MainScreen(viewModel: MainViewModel, settings: Settings) {
    val context = LocalContext.current
    val externalActions = rememberExternalActions()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ongoingCall by viewModel.ongoingCall.collectAsStateWithLifecycle()
    val tab = uiState.tab ?: return
    // Keeps the scroll position of a tab while another one is shown.
    val tabStates = rememberSaveableStateHolder()

    DefaultDialerRequest()
    MessageToast(message = uiState.message, onShown = viewModel::onMessageShown)
    BackHandler(enabled = tab == Tab.SETTINGS) { viewModel.onTabSelected(Tab.RECENTS) }

    HomeScaffold(
        title = if (tab == Tab.SETTINGS) null else stringResource(titleRes(tab)),
        isSearching = uiState.isSearching,
        searchText = uiState.searchText,
        searchHintRes = if (tab == Tab.CONTACTS) {
            R.string.hint_search_contacts
        } else {
            R.string.hint_search_recents
        },
        onSearchOpen = viewModel.search::open,
        onSearchTextChange = viewModel.search::changeText,
        onSearchClose = viewModel.search::close,
        bottomBar = {
            MainNavigationBar(
                selectedTab = tab,
                onTabSelected = viewModel::onTabSelected,
                onDialpadClick = viewModel::onDialpadOpen,
                onAddContactClick = { externalActions.createContact() },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        },
    ) { listPadding ->
        ongoingCall?.let {
            Box(modifier = Modifier.padding(bottom = Spacing.Small)) {
                OngoingCallBanner(
                    ongoingCall = it,
                    onClick = { context.startActivity(Intent(context, CallActivity::class.java)) },
                )
            }
        }
        tabStates.SaveableStateProvider(tab) {
            when (tab) {
                Tab.RECENTS -> RecentsScreen(
                    filter = uiState.searchText,
                    contentPadding = listPadding,
                    areSwipeActionsEnabled = settings.areSwipeActionsEnabled,
                    onItemClick = {
                        viewModel.onCallerSelected(CallerTarget.RecentTarget(it.latest.id))
                    },
                    onItemLongClick = { externalActions.copyToClipboard(it.latest.number) },
                    onCall = viewModel::onCall,
                    onMessage = externalActions::openSms,
                )

                Tab.CONTACTS -> ContactsScreen(
                    filter = uiState.searchText,
                    contentPadding = listPadding,
                    areSwipeActionsEnabled = settings.areSwipeActionsEnabled,
                    onItemClick = {
                        viewModel.onCallerSelected(CallerTarget.ContactTarget(it.id))
                    },
                    onCall = viewModel::onCall,
                    onMessage = externalActions::openSms,
                )

                Tab.SETTINGS -> SettingsScreen(contentPadding = listPadding)
            }
        }
    }

    BottomSheet(
        visible = uiState.isDialpadOpen,
        skipPartiallyExpanded = true,
        onDismiss = viewModel::onDialpadClose,
    ) {
        DialpadScreen(initialNumber = uiState.dialNumber)
    }

    BottomSheet(visible = uiState.selectedCaller != null, onDismiss = viewModel::onCallerDismiss) {
        uiState.selectedCaller?.let {
            CallerScreen(target = it, onDismiss = viewModel::onCallerDismiss)
        }
    }
}
