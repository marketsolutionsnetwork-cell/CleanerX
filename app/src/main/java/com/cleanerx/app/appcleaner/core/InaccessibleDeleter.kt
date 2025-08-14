package com.cleanerx.app.appcleaner.core

import com.cleanerx.app.R
import com.cleanerx.app.appcleaner.core.automation.ClearCacheTask
import com.cleanerx.app.appcleaner.core.scanner.InaccessibleCache
import com.cleanerx.app.appcleaner.core.scanner.InaccessibleCacheProvider
import com.cleanerx.app.automation.core.AutomationManager
import com.cleanerx.app.automation.core.errors.AutomationUnavailableException
import com.cleanerx.app.automation.core.errors.UserCancelledAutomationException
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.flow.throttleLatest
import com.cleanerx.app.common.pkgs.features.InstallId
import com.cleanerx.app.common.pkgs.isSystemApp
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.progress.increaseProgress
import com.cleanerx.app.common.progress.updateProgressCount
import com.cleanerx.app.common.progress.updateProgressPrimary
import com.cleanerx.app.common.progress.updateProgressSecondary
import com.cleanerx.app.common.user.UserManager2
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.timeout
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.isActive
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds


class InaccessibleDeleter @Inject constructor(
    private val dispatcherProvider: DispatcherProvider,
    private val userManager: UserManager2,
    private val automationManager: AutomationManager,
    private val adbManager: AdbManager,
    private val pkgOps: PkgOps,
    private val inaccessibleCacheProvider: InaccessibleCacheProvider,
) : Progress.Host, Progress.Client {

    private val progressPub = MutableStateFlow<Progress.Data?>(
        Progress.Data(primary = com.cleanerx.app.common.R.string.general_progress_preparing.toCaString())
    )
    override val progress: Flow<Progress.Data?> = progressPub.throttleLatest(250)

    override fun updateProgress(update: (Progress.Data?) -> Progress.Data?) {
        progressPub.value = update(progressPub.value)
    }

    suspend fun deleteInaccessible(
        snapshot: AppCleaner.Data,
        targetPkgs: Collection<InstallId>?,
        useAutomation: Boolean,
        isBackground: Boolean,
    ): InaccDelResult {
        log(TAG, INFO) { "deleteInaccessible() targetPkgs=${targetPkgs?.size}, $useAutomation" }

        updateProgressPrimary(com.cleanerx.app.common.R.string.general_progress_preparing)
        updateProgressSecondary(CaString.EMPTY)
        updateProgressCount(Progress.Count.Indeterminate())

        val targetJunk = targetPkgs
            ?.mapNotNull { tp -> snapshot.junks.singleOrNull { it.identifier == tp } }
            ?: snapshot.junks

        val currentUser = userManager.currentUser()

        val targetInaccessible = targetJunk
            .filter { it.inaccessibleCache != null }
            .filter {
                // Without root, we shouldn't have inaccessible caches from other users
                val isCurrentUser = it.identifier.userHandle == currentUser.handle
                if (!isCurrentUser) {
                    log(TAG, WARN) { "Unexpected inaccessible data from other users: $it" }
                }
                isCurrentUser
            }
            .sortedByDescending { it.inaccessibleCache?.totalSize }

        return deleteInaccessible(
            targetInaccessible,
            isAllApps = targetPkgs == null,
            useAutomation = useAutomation,
            isBackground = isBackground,
        )
    }

    private suspend fun deleteInaccessible(
        targets: Collection<AppJunk>,
        isAllApps: Boolean,
        useAutomation: Boolean,
        isBackground: Boolean,
    ): InaccDelResult {
        log(TAG) { "${targets.size} inaccessible caches to delete." }
        if (targets.isEmpty()) return InaccDelResult()

        val successTargets = mutableListOf<InstallId>()
        val failedTargets = mutableMapOf<InstallId, Exception>()

        if (adbManager.canUseAdbNow() && isAllApps) {
            val adbResult = trimCachesWithAdb(targets)
            successTargets.addAll(adbResult.succesful)
            failedTargets.putAll(adbResult.failed)
        }

        if (useAutomation && targets.size != successTargets.size) {
            log(TAG, WARN) { "Using accessibility service to delete inaccessible caches." }
            updateProgressPrimary(R.string.appcleaner_automation_loading)
            updateProgressSecondary(CaString.EMPTY)
            updateProgressCount(Progress.Count.Indeterminate())

            val remainingTargets = targets.filter { !successTargets.contains(it.identifier) }

            log(TAG) { "Processing ${remainingTargets.size} remaining inaccessible caches" }
            remainingTargets.forEach { log(TAG, VERBOSE) { "Remaining ACS target: $it" } }

            val successLive = mutableSetOf<InstallId>()
            val failedLive = mutableMapOf<InstallId, Exception>()

            val acsTask = ClearCacheTask(
                targets = remainingTargets.map { it.identifier },
                returnToApp = !isBackground,
                onSuccess = { successLive.add(it) },
                onError = { id, error -> failedLive[id] = error }
            )
            val result = try {
                automationManager.submit(acsTask) as ClearCacheTask.Result
            } catch (e: AutomationUnavailableException) {
                throw InaccessibleDeletionException(e)
            } catch (e: UserCancelledAutomationException) {
                log(TAG, WARN) { "User has cancelled ($e), forwarding live progress: $successLive" }
                ClearCacheTask.Result(
                    successful = successLive,
                    failed = failedLive,
                )
            }

            successTargets.addAll(result.successful)
            failedTargets.putAll(result.failed)
        } else if (!useAutomation) {
            log(TAG, INFO) { "useAutomation=false" }
        }

        return InaccDelResult(
            succesful = successTargets.toSet(),
            failed = failedTargets,
        )
    }

    private suspend fun trimCachesWithAdb(targets: Collection<AppJunk>): InaccDelResult {
        log(TAG) { "Using ADB to delete inaccessible caches" }
        updateProgressPrimary(R.string.appcleaner_progress_shizuku_deleting_caches)
        updateProgressSecondary(com.cleanerx.app.common.R.string.general_progress_loading_app_data)

        val trimCandidates = targets.filter { !it.pkg.isSystemApp }
        updateProgressCount(Progress.Count.Counter(trimCandidates.size))

        val successTargets = mutableSetOf<InstallId>()
        val failedTargets = mutableMapOf<InstallId, Exception>()

        try {
            pkgOps.trimCaches(Long.MAX_VALUE)

            log(TAG) { "Waiting for trimCaches to take effect..." }
            delay(3000)

            val trimCacheResults = trimCandidates
                .asFlow()
                .flowOn(dispatcherProvider.IO)
                .flatMapMerge { junk: AppJunk ->
                    val beforeInfo = junk.inaccessibleCache!!

                    suspend {
                        log(TAG) { "Observing status for ${junk.identifier}" }
                        var newInfo: InaccessibleCache? = null

                        while (currentCoroutineContext().isActive) {
                            newInfo = inaccessibleCacheProvider.determineCache(junk.pkg)
                            when {
                                newInfo == null -> {
                                    log(TAG, WARN) { "Failed to query $beforeInfo" }
                                    break
                                }

                                newInfo.totalSize != beforeInfo.totalSize -> {
                                    log(TAG, VERBOSE) { "Size has changed $beforeInfo -> $newInfo" }
                                    break
                                }

                                else -> {
                                    log(TAG, VERBOSE) { "Size has not decreased yet for $newInfo" }
                                    delay(500L + 100 * (0..10).random())
                                }
                            }
                        }

                        junk to newInfo
                    }.asFlow()
                }
                .onEach { increaseProgress() }
                .timeout(10.seconds)
                .catch { log(TAG, WARN) { "Size observations failed: $it" } }
                .toList()

            log(TAG) { "Checking trimCaches result: $trimCacheResults" }
            updateProgressCount(Progress.Count.Indeterminate())

            trimCacheResults.forEach { (junk, result) ->
                if (result != null) {
                    log(TAG) { "trimCache successful for ${junk.identifier}" }
                    successTargets.add(junk.identifier)
                } else {
                    log(TAG, WARN) { "trimCache failed for ${junk.identifier}" }
                    failedTargets[junk.identifier] =
                        IllegalStateException("trimCache failed, single:${junk.identifier}")
                }
            }
        } catch (e: Exception) {
            log(TAG, ERROR) { "Trimming caches failed: ${e.asLog()}" }
            trimCandidates.forEach {
                failedTargets[it.identifier] = IllegalStateException("trimCache failed, multi:${it.identifier}")
            }
        }

        return InaccDelResult(
            succesful = successTargets,
            failed = failedTargets
        )
    }

    data class InaccDelResult(
        val succesful: Set<InstallId> = emptySet(),
        val failed: Map<InstallId, Exception> = emptyMap(),
    )

    companion object {
        private val TAG = logTag("AppCleaner", "Deleter", "Inaccessible")
    }
}
