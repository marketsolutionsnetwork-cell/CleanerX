package com.cleanerx.app.common.pkgs.sources

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.permissions.Permission
import com.cleanerx.app.common.pkgs.PkgDataSource
import com.cleanerx.app.common.pkgs.container.ArchivedPkg
import com.cleanerx.app.common.pkgs.container.HiddenPkg
import com.cleanerx.app.common.pkgs.container.UninstalledPkg
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.features.InstallerInfo
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.user.UserHandle2
import com.cleanerx.app.common.user.UserManager2
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class NotInstalledPkgsSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pkgOps: PkgOps,
    private val rootManager: RootManager,
    private val adbManager: AdbManager,
    private val userManager: UserManager2,
) : PkgDataSource {

    private val targetFlags = MATCH_ARCHIVED_PACKAGES or PackageManager.MATCH_UNINSTALLED_PACKAGES.toLong()
    private val cachedZeroFlagPkgs = mutableMapOf<UserHandle2, Set<PackageInfo>>()

    override suspend fun getPkgs(): Collection<Installed> = pkgOps.useRes {
        log(TAG) { "getPkgs()" }

        if (hasApiLevel(30) && !Permission.QUERY_ALL_PACKAGES.isGranted(context)) {
            log(TAG, ERROR) { "QUERY_ALL_PACKAGES is not granted !?" }
            throw QueryAllPkgsPermissionMissing()
        }

        cachedZeroFlagPkgs.clear()

        val pkgs = mutableListOf<Installed>().apply { addAll(coreList()) }

        if (rootManager.canUseRootNow() || adbManager.canUseAdbNow()) {
            val extraPkgs = userSpecific().filter { pkg ->
                !pkgs.any { it.id == pkg.id && it.userHandle == pkg.userHandle }
            }

            log(TAG) { "${extraPkgs.size} extra pkgs in addition to ${pkgs.size} core list" }
            if (Bugs.isTrace) {
                extraPkgs.forEachIndexed { index, installed -> log(TAG, VERBOSE) { "Extra pkg #$index: $installed" } }
            }

            pkgs.addAll(extraPkgs)
        }

        cachedZeroFlagPkgs.clear()

        log(TAG, VERBOSE) { "getPkgs(): Total ${pkgs.size}" }

        pkgs
            .distinctBy { "${it.packageName}:${it.userHandle.handleId}" }
            .also { log(TAG, VERBOSE) { "getPkgs(): Unique ${it.size}" } }
    }

    // Faster than doing single pkg queries to determine if an app is hidden
    private suspend fun getNormalApps(userHandle2: UserHandle2): Map<String, PackageInfo> {
        if (cachedZeroFlagPkgs.containsKey(userHandle2)) return cachedZeroFlagPkgs[userHandle2]!!.associateBy { it.packageName }
        val newLookUp = pkgOps.queryPkgs(0L, userHandle2).toSet()
        cachedZeroFlagPkgs[userHandle2] = newLookUp
        return newLookUp.associateBy { it.packageName }
    }

    private suspend fun coreList(): Collection<Installed> {
        log(TAG, VERBOSE) { "coreList()" }

        return pkgOps.queryPkgs(targetFlags).toPkgs(userManager.currentUser().handle).also {
            log(TAG, VERBOSE) { "coreList(): ${it.size} pkgs" }
            if (Bugs.isTrace) {
                it.onEachIndexed { no, item -> log(TAG, VERBOSE) { "coreList(): #$no - $item" } }
            }
        }
    }

    private suspend fun userSpecific(): Collection<Installed> {
        log(TAG, VERBOSE) { "userSpecific()" }

        return userManager
            .otherUsers()
            .map { profile ->
                pkgOps.queryPkgs(targetFlags, profile.handle).toPkgs(profile.handle).also {
                    log(TAG, VERBOSE) { "userSpecific(): ${it.size} pkgs for $profile" }
                    if (Bugs.isTrace) {
                        it.onEachIndexed { no, item -> log(TAG, VERBOSE) { "userSpecific(): #$no - $item" } }
                    }
                }
            }
            .flatten()
    }

    private suspend fun Collection<PackageInfo>.toPkgs(handle: UserHandle2): Collection<Installed> {
        log(TAG, VERBOSE) { "Before conversion: ${this.size} `PackageInfo` items" }
        val installerData = pkgOps.getInstallerData(this)
        val converted = mapNotNull { pkgInfo ->
            when {
                // Order matters
                pkgInfo.isUninstalled() -> UninstalledPkg(
                    packageInfo = pkgInfo,
                    userHandle = handle
                ).also { log(TAG, VERBOSE) { "UninstalledPkg: $it" } }

                pkgInfo.isArchived() -> ArchivedPkg(
                    packageInfo = pkgInfo,
                    userHandle = handle,
                    installerInfo = installerData[pkgInfo] ?: InstallerInfo()
                ).also { log(TAG, VERBOSE) { "ArchivedPkg: $it" } }

                pkgInfo.isHidden(handle) -> HiddenPkg(
                    packageInfo = pkgInfo,
                    userHandle = handle,
                ).also { log(TAG, VERBOSE) { "HiddenPkg: $it" } }

                else -> null
            }
        }
        log(TAG, VERBOSE) { "After conversion: ${converted.size} `Installed` items" }
        return converted
    }

    private val PackageInfo.privateFlags: Int
        get() {
            return try {
                @SuppressLint("DiscouragedPrivateApi")
                val privateFlagsField = applicationInfo!!.javaClass.getDeclaredField("privateFlags").apply {
                    isAccessible = true
                }
                privateFlagsField.getInt(applicationInfo)
            } catch (_: Exception) {
                log(TAG, WARN) { "Failed to get privateFlags for ${this.packageName}" }
                0
            }
        }

    private suspend fun PackageInfo.isArchived(): Boolean = hasApiLevel(35) && applicationInfo?.sourceDir == null

    private suspend fun PackageInfo.isUninstalled(): Boolean = when {
        !hasApiLevel(29) -> {
            val sourceDir = applicationInfo?.sourceDir
            try {
                sourceDir?.let { !File(it).exists() } ?: true
            } catch (e: Exception) {
                log(TAG, WARN) { "Failed to check if $sourceDir exists for $packageName:\n${e.asLog()}" }
                false
            }
        }

        else -> (privateFlags and PRIVATE_FLAG_HAS_FRAGILE_USER_DATA) != 0
    }

    private suspend fun PackageInfo.isHidden(handle: UserHandle2): Boolean =
        getNormalApps(handle)[packageName] == null

    @Module @InstallIn(SingletonComponent::class)
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: NotInstalledPkgsSource): PkgDataSource
    }

    companion object {
        // TODO Update when using API35: MATCH_ARCHIVED_PACKAGES
        private const val MATCH_ARCHIVED_PACKAGES = 0x100000000L // 4294967296L
        private const val PRIVATE_FLAG_HAS_FRAGILE_USER_DATA = 1 shl 24
        private val TAG = logTag("Pkg", "Repo", "Source", "NotInstalledPkgs")
    }
}