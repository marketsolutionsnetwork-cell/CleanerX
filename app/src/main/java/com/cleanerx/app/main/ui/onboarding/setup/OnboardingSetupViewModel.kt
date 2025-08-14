package com.cleanerx.app.main.ui.onboarding.setup

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.WebpageTool
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.datastore.valueBlocking
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.main.core.GeneralSettings
import com.cleanerx.app.main.ui.dashboard.items.*
import com.cleanerx.app.setup.SetupScreenOptions
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class OnboardingSetupViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val generalSettings: GeneralSettings,
    private val webpageTool: WebpageTool,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    fun finishOnboarding() {
        log(TAG) { "finishOnboarding()" }
        generalSettings.isOnboardingCompleted.valueBlocking = true
        OnboardingSetupFragmentDirections.actionOnboardingSetupFragmentToSetupFragment(
            options = SetupScreenOptions(isOnboarding = true)
        ).navigate()
    }

    companion object {
        private val TAG = logTag("Onboarding", "Setup", "ViewModel")
    }
}