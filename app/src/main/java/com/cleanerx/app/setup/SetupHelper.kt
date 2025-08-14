package com.cleanerx.app.setup

import dagger.Reusable
import com.cleanerx.app.common.SystemSettingsProvider
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.permissions.Permission
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.user.UserManager2
import com.cleanerx.app.common.user.ourInstall
import javax.inject.Inject

@Reusable
class SetupHelper @Inject constructor(
    private val adbManager: AdbManager,
    private val rootManager: RootManager,
    private val settingsProvider: SystemSettingsProvider,
    private val pkgOps: PkgOps,
    private val userManager2: UserManager2,
) {

    suspend fun checkGrantPermissions(): Boolean {
        if (adbManager.canUseAdbNow()) {
            log(TAG, VERBOSE) { "ensureGrantPermission() available via ADB" }
            return true
        }

        if (rootManager.canUseRootNow()) {
            log(TAG, VERBOSE) { "ensureGrantPermission() available via Root" }
            return true
        }

        log(TAG, VERBOSE) { "ensureGrantPermission() is not available" }
        return false
    }

    suspend fun hasSecureSettings(): Boolean = settingsProvider.hasSecureWriteAccess().also {
        log(TAG, VERBOSE) { "hasSecureSettings(): $it" }
    }

    suspend fun setSecureSettings(granted: Boolean): Boolean {
        log(TAG) { "setSecureSettings(granted=$granted)" }

        if (granted == settingsProvider.hasSecureWriteAccess()) {
            log(TAG, VERBOSE) { "setSecureSettings(granted=$granted): We already have desired access state" }
            return true
        }

        if (!checkGrantPermissions()) {
            log(TAG) { "setSecureSettings(granted=$granted): Can't gain grant permissions" }
            return false
        }

        if (granted) {
            pkgOps.grantPermission(userManager2.ourInstall(), Permission.WRITE_SECURE_SETTINGS)
        } else {
            pkgOps.revokePermission(userManager2.ourInstall(), Permission.WRITE_SECURE_SETTINGS)
        }

        if (granted == settingsProvider.hasSecureWriteAccess()) {
            log(TAG, INFO) { "setSecureSettings(granted=$granted): We achieved desired access state :)" }
        } else {
            log(TAG, ERROR) { "setSecureSettings(granted=$granted): Failed to achieve desired access state :(" }
        }

        return true
    }

    companion object {
        private val TAG = logTag("Setup", "Healer", "Helper")
    }
}