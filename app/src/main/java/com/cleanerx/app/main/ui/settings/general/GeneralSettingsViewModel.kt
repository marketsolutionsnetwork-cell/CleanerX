package com.cleanerx.app.main.ui.settings.general

import android.annotation.SuppressLint
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.locale.LocaleManager
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.updater.UpdateChecker
import com.cleanerx.app.common.upgrade.UpgradeRepo
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class GeneralSettingsViewModel @Inject constructor(
    dispatcherProvider: DispatcherProvider,
    upgradeRepo: UpgradeRepo,
    private val updateChecker: UpdateChecker,
    private val localeManager: LocaleManager,
) : ViewModel3(dispatcherProvider) {

    val isPro = upgradeRepo.upgradeInfo.map { it.isPro }.asLiveData2()

    val isUpdateCheckSupported = flow { emit(updateChecker.isCheckSupported()) }.asLiveData2()

    val currentLocales = localeManager.currentLocales.asLiveData2()

    @SuppressLint("NewApi")
    fun showLanguagePicker() = launch {
        log(TAG) { "showLanguagPicker()" }
        if (hasApiLevel(33)) {
            localeManager.showLanguagePicker()
        } else {
            throw IllegalStateException("This should not be clickable below API 33...")
        }
    }

    companion object {
        private val TAG = logTag("Settings", "General", "ViewModel")
    }
}