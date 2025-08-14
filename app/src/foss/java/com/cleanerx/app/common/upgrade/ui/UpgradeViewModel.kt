package com.cleanerx.app.common.upgrade.ui

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.uix.ViewModel3
import com.cleanerx.app.common.upgrade.core.UpgradeRepoFoss
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class UpgradeViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    private val upgradeRepo: UpgradeRepoFoss,
) : ViewModel3(dispatcherProvider = dispatcherProvider) {

    private val navArgs by handle.navArgs<UpgradeFragmentArgs>()

    init {
        if (!navArgs.forced) {
            upgradeRepo.upgradeInfo
                .filter { it.isPro }
                .take(1)
                .onEach { popNavStack() }
                .launchInViewModel()
        }
    }

    val state = upgradeRepo.upgradeInfo
        .map { it as UpgradeRepoFoss.Info }
        .map { current ->
            if (!current.isPro && current.error != null) {
                // Linter bug
                @Suppress("UNNECESSARY_NOT_NULL_ASSERTION")
                errorEvents.postValue(current.error!!)
            }
            State()
        }
        .asLiveData2()

    fun goGithubSponsors() {
        log(TAG) { "goGithubSponsors()" }
        upgradeRepo.launchGithubSponsorsUpgrade()
        popNavStack()
    }

    data class State(
        val tbd: UUID = UUID.randomUUID()
    )

    companion object {
        private val TAG = logTag("Upgrade", "ViewModel")
    }
}