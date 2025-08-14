package com.cleanerx.app.appcontrol.core.uninstall

import android.content.Context
import android.content.Intent
import android.net.Uri
import dagger.Reusable
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.appcontrol.core.AppControl
import com.cleanerx.app.appcontrol.core.AppInfo
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.coroutine.AppScope
import com.cleanerx.app.common.coroutine.DispatcherProvider
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.PkgRepo
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.isSystemApp
import com.cleanerx.app.common.pkgs.isUpdatedSystemApp
import com.cleanerx.app.common.pkgs.pkgs
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.sharedresource.HasSharedResource
import com.cleanerx.app.common.sharedresource.SharedResource
import com.cleanerx.app.common.sharedresource.adoptChildResource
import com.cleanerx.app.common.shell.ShellOps
import com.cleanerx.app.common.shell.ipc.ShellOpsCmd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.plus
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import kotlin.math.roundToLong

@Reusable
class Uninstaller @Inject constructor(
    @AppScope private val appScope: CoroutineScope,
    dispatcherProvider: DispatcherProvider,
    @ApplicationContext private val context: Context,
    private val pkgRepo: PkgRepo,
    private val shellOps: ShellOps,
    private val rootManager: RootManager,
    private val adbManager: AdbManager,
) : HasSharedResource<Any> {

    override val sharedResource = SharedResource.createKeepAlive(TAG, appScope + dispatcherProvider.IO)

    // TODO Uninstalling for archived apps
    suspend fun uninstall(app: AppInfo) {
        log(TAG, VERBOSE) { "uninstall($app)" }

        when {
            app.pkg.isUpdatedSystemApp -> {
                log(TAG, INFO) { "Uninstalling system app update... (${app.pkg.versionName}[${app.pkg.versionCode}])" }
            }

            app.pkg.isSystemApp -> {
                log(TAG, INFO) { "Uninstalling system app..." }
            }
        }

        when {
            rootManager.canUseRootNow() -> {
                log(TAG) { "Using ROOT to uninstall ${app.installId}" }

                val userId = app.installId.userHandle.handleId
                val pkgName = app.installId.pkgId.name
                val shellCmd = ShellOpsCmd("pm uninstall --user $userId $pkgName")

                adoptChildResource(shellOps)
                val result = shellOps.execute(shellCmd, mode = ShellOps.Mode.ROOT)
                log(TAG) { "Uninstall command via ROOT result: $result" }
                if (!result.isSuccess) {
                    throw UninstallException(
                        installId = app.installId,
                        cause = IllegalStateException(result.errors.joinToString())
                    )
                }
            }

            adbManager.canUseAdbNow() -> {
                log(TAG) { "Using ADB to uninstall ${app.installId}" }

                val userId = app.installId.userHandle.handleId
                val pkgName = app.installId.pkgId.name
                val shellCmd = ShellOpsCmd("pm uninstall --user $userId $pkgName")

                adoptChildResource(shellOps)
                val result = shellOps.execute(shellCmd, mode = ShellOps.Mode.ADB)
                log(TAG) { "Uninstall command via ADB result: $result" }
                if (!result.isSuccess) {
                    throw UninstallException(
                        installId = app.installId,
                        cause = IllegalStateException(result.errors.joinToString())
                    )
                }
            }

            else -> {
                log(TAG) { "Using normal intent to uninstall ${app.installId}" }
                val appSettingsIntent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:${app.installId.pkgId.name}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(appSettingsIntent)
            }
        }

        try {
            val timeoutSeconds = maxOf(
                // Default
                60,
                // 15s per 100MB
                app.sizes?.total?.let { 15 * (it / (100f * 1048576)) }?.roundToLong() ?: 0L
            )
            log(TAG) { "Waiting for system uninstall process (timeout=$timeoutSeconds)" }
            var downgrade: Installed? = null
            // Wait until the app or update is no longer installed
            withTimeout(timeoutSeconds * 1000) {
                val postUninstallPkgs = pkgRepo.pkgs().first { pkgs ->
                    pkgs.none { it.installId == app.installId && it.versionCode == app.pkg.versionCode }
                }
                downgrade = postUninstallPkgs.firstOrNull { it.installId == app.installId }
            }
            log(TAG) { "Successfully uninstalled ${app.installId}" }

            downgrade?.let {
                log(TAG, INFO) { "Uninstalled, but still exists. DOWNGRADE to ${it.versionName} (${it.versionCode})" }
            }
        } catch (e: Exception) {
            log(TAG, ERROR) { "Failed to uninstall ${app.installId}: ${e.asLog()}" }
            throw UninstallException(installId = app.installId, cause = e)
        }

        AppControl.lastUninstalledPkg = app.installId.pkgId
    }

    companion object {
        private val TAG = logTag("AppControl", "Uninstaller")
    }

}