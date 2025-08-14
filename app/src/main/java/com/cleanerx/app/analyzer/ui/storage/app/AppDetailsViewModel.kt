package com.cleanerx.app.analyzer.ui.storage.app

import android.content.Context
import android.content.Intent
import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.analyzer.core.Analyzer
import com.cleanerx.app.analyzer.core.device.DeviceStorage
import com.cleanerx.app.analyzer.core.storage.AppDeepScanTask
import com.cleanerx.app.analyzer.core.storage.categories.AppCategory
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppCodeVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppDataVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsAppMediaVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsExtraDataVH
import com.cleanerx.app.analyzer.ui.storage.app.items.AppDetailsHeaderVH
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.navigation.navArgs
import com.cleanerx.app.common.pkgs.getSettingsIntent
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.ViewModel3
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    @Suppress("unused") private val handle: SavedStateHandle,
    dispatcherProvider: DispatcherProvider,
    @Suppress("StaticFieldLeak") @ApplicationContext private val context: Context,
    private val analyzer: Analyzer,
) : ViewModel3(dispatcherProvider) {

    private val navArgs by handle.navArgs<AppDetailsFragmentArgs>()
    private val targetStorageId = navArgs.storageId
    private val targetInstallId = navArgs.installId

    init {
        // Handle process death+restore
        analyzer.data
            .filter { it.findPkg() == null }
            .take(1)
            .onEach {
                log(TAG, WARN) { "Can't find app for $targetInstallId on $targetStorageId" }
                popNavStack()
            }
            .launchInViewModel()

        analyzer.data
            .mapNotNull { it.findPkg() }
            .take(1)
            .filter { it.isShallow }
            .onEach {
                log(TAG) { "Current stats are shallow, initiating deep scan" }
                analyzer.submit(AppDeepScanTask(targetStorageId, targetInstallId))
            }
            .launchInViewModel()
    }

    private fun Analyzer.Data.findPkg(): AppCategory.PkgStat? {
        val appContent = categories[targetStorageId]?.filterIsInstance<AppCategory>()?.singleOrNull()
        return appContent?.pkgStats?.get(targetInstallId)
    }

    fun refresh() = launch {
        log(TAG) { "refresh()" }
        analyzer.submit(AppDeepScanTask(targetStorageId, targetInstallId))
    }

    val state = combine(
        // Handle process death+restore
        analyzer.data.filter { it.findPkg() != null },
        analyzer.progress,
    ) { data, progress ->
        val storage = data.storages.single { it.id == targetStorageId }
        val pkgStat = data.findPkg()!!

        val items = mutableListOf<AppDetailsAdapter.Item>()

        AppDetailsHeaderVH.Item(
            storage = storage,
            pkgStat = pkgStat,
            onSettingsClicked = {
                val intent = pkgStat.pkg.getSettingsIntent(context).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Launching system settings intent failed: ${e.asLog()}" }
                    errorEvents.postValue(e)
                }
            }
        ).run { items.add(this) }

        pkgStat.appCode
            ?.let {
                AppDetailsAppCodeVH.Item(
                    storage = storage,
                    pkgStat = pkgStat,
                    group = it,
                    onViewAction = {
                        AppDetailsFragmentDirections.actionAppDetailsFragmentToContentFragment(
                            storageId = targetStorageId,
                            groupId = pkgStat.appCode.id,
                            installId = pkgStat.id,
                        ).navigate()
                    }
                )
            }
            ?.run { items.add(this) }

        pkgStat.appData
            ?.let {
                AppDetailsAppDataVH.Item(
                    storage = storage,
                    pkgStat = pkgStat,
                    group = it,
                    onViewAction = {
                        AppDetailsFragmentDirections.actionAppDetailsFragmentToContentFragment(
                            storageId = targetStorageId,
                            groupId = pkgStat.appData.id,
                            installId = pkgStat.id,
                        ).navigate()
                    }
                )
            }
            ?.run { items.add(this) }

        pkgStat.appMedia
            ?.let {
                AppDetailsAppMediaVH.Item(
                    storage = storage,
                    pkgStat = pkgStat,
                    group = it,
                    onViewAction = {
                        AppDetailsFragmentDirections.actionAppDetailsFragmentToContentFragment(
                            storageId = targetStorageId,
                            groupId = pkgStat.appMedia.id,
                            installId = pkgStat.id,
                        ).navigate()
                    }
                )
            }
            ?.run { items.add(this) }

        pkgStat.extraData
            ?.let {
                AppDetailsExtraDataVH.Item(
                    storage = storage,
                    pkgStat = pkgStat,
                    group = it,
                    onViewAction = {
                        AppDetailsFragmentDirections.actionAppDetailsFragmentToContentFragment(
                            storageId = targetStorageId,
                            groupId = pkgStat.extraData.id,
                            installId = pkgStat.id,
                        ).navigate()
                    }
                )
            }
            ?.run { items.add(this) }

        State(
            storage = storage,
            pkgStat = pkgStat,
            items = items,
            progress = progress,
        )
    }.asLiveData2()

    data class State(
        val storage: DeviceStorage,
        val pkgStat: AppCategory.PkgStat,
        val items: List<AppDetailsAdapter.Item>?,
        val progress: Progress.Data?,
    )

    companion object {
        private val TAG = logTag("Analyzer", "App", "Details", "ViewModel")
    }
}