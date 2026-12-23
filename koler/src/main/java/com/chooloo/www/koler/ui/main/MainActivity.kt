package com.chooloo.www.koler.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chooloo.www.chooloolib.ui.common.BaseActivity
import com.chooloo.www.koler.AppConstants
import com.chooloo.www.koler.device.AppLock
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivity() {
    @Inject lateinit var appLock: AppLock

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleIntent(intent)
        setChoolooContent { settings ->
            val isUnlocked by appLock.isUnlocked.collectAsStateWithLifecycle()
            if (settings.isAppLockEnabled && !isUnlocked) {
                LockScreen(onUnlock = { appLock.requestUnlock(this) })
            } else {
                MainScreen(viewModel = mainViewModel, settings = settings)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        appLock.onReturn()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) appLock.onLeave()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        when (intent.action) {
            AppConstants.ACTION_SHOW_MISSED_CALLS -> mainViewModel.onMissedCallsOpened()

            Intent.ACTION_DIAL, Intent.ACTION_VIEW ->
                intent.data?.schemeSpecificPart?.let(mainViewModel::onDialNumber)
        }
    }
}
