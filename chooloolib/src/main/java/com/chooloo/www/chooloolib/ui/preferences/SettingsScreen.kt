package com.chooloo.www.chooloolib.ui.preferences

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.ui.components.Group
import com.chooloo.www.chooloolib.ui.components.GroupRow
import com.chooloo.www.chooloolib.ui.components.MessageToast
import com.chooloo.www.chooloolib.ui.components.ScreenTopBar

private enum class SettingsPage(
    val icon: ImageVector,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
) {
    LOOK(Icons.Rounded.Palette, R.string.settings_look, R.string.settings_look_explain),
    PRIVACY(Icons.Rounded.Key, R.string.settings_privacy, R.string.settings_privacy_explain),
    SHIELD(Icons.Rounded.Shield, R.string.settings_shield, R.string.settings_shield_explain),
    CALLS(Icons.Rounded.Call, R.string.settings_calls, R.string.settings_calls_explain),
    ABOUT(Icons.Rounded.Info, R.string.settings_about, R.string.settings_about_explain),
}

@Composable
fun SettingsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: PreferencesViewModel = hiltViewModel(),
) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    MessageToast(message = message, onShown = viewModel::onMessageShown)
    val settings = viewModel.settings.collectAsStateWithLifecycle().value ?: return
    var openPage by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    BackHandler(enabled = openPage != null) { openPage = null }

    AnimatedContent(targetState = openPage, label = "settingsPage") { page ->
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = stringResource(page?.titleRes ?: R.string.settings),
                onBack = page?.let { { openPage = null } },
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding),
            ) {
                when (page) {
                    null -> Group {
                        SettingsPage.entries.forEach {
                            GroupRow(
                                icon = it.icon,
                                title = stringResource(it.titleRes),
                                subtitle = stringResource(it.subtitleRes),
                                onClick = { openPage = it },
                            )
                        }
                    }

                    SettingsPage.LOOK -> LookSettings(settings, viewModel::update)

                    SettingsPage.PRIVACY -> PrivacySettings(
                        settings = settings,
                        onChange = viewModel::update,
                        onRetention = viewModel::onHistoryRetentionSelected,
                        onClearHistory = viewModel::onClearRecentsClick,
                    )

                    SettingsPage.SHIELD -> ShieldSettings(settings, viewModel::update)

                    SettingsPage.CALLS -> CallSettings(settings, viewModel::update)

                    SettingsPage.ABOUT -> AboutSettings()
                }
            }
        }
    }
}
