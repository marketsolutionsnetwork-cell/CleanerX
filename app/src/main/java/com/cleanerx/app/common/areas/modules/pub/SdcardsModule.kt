package com.cleanerx.app.common.areas.modules.pub

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.adb.AdbManager
import com.cleanerx.app.common.adb.canUseAdbNow
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.modules.DataAreaModule
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.local.LocalGateway
import com.cleanerx.app.common.files.local.LocalPath
import com.cleanerx.app.common.files.saf.SAFGateway
import com.cleanerx.app.common.rngString
import com.cleanerx.app.common.root.RootManager
import com.cleanerx.app.common.root.canUseRootNow
import com.cleanerx.app.common.storage.PathMapper
import com.cleanerx.app.common.storage.StorageEnvironment
import com.cleanerx.app.common.user.UserManager2
import java.io.IOException
import javax.inject.Inject

@Reusable
class SdcardsModule @Inject constructor(
    private val storageEnvironment: StorageEnvironment,
    private val userManager2: UserManager2,
    private val gatewaySwitch: GatewaySwitch,
    private val pathMapper: PathMapper,
    private val rootManager: RootManager,
    private val adbManager: AdbManager,
) : DataAreaModule {

    override suspend fun firstPass(): Collection<DataArea> {
        val sdcards = mutableSetOf<DataArea>()

        // TODO we are not getting multiuser sdcards
        storageEnvironment.getPublicPrimaryStorage(userManager2.currentUser().handle)
            ?.let { determineAreaAccessPath(it) }
            ?.let {
                DataArea(
                    path = it,
                    type = DataArea.Type.SDCARD,
                    userHandle = userManager2.currentUser().handle,
                    flags = setOf(DataArea.Flag.PRIMARY),
                )
            }
            ?.run { sdcards.add(this) }

        // Secondary storage is not user specific, e.g. /storage/3135-3132/Android/data
        storageEnvironment.getPublicSecondaryStorage(userManager2.currentUser().handle)
            .mapNotNull { determineAreaAccessPath(it) }
            .map {
                DataArea(
                    path = it,
                    type = DataArea.Type.SDCARD,
                    userHandle = userManager2.systemUser().handle,
                    flags = emptySet(),
                )
            }
            .run { sdcards.addAll(this) }

        log(TAG, VERBOSE) { "firstPass():$sdcards" }

        return sdcards
    }

    private suspend fun determineAreaAccessPath(targetPath: LocalPath): APath? {
        // Normal
        targetPath.let { localPath ->
            val localGateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

            val testFile = localPath.child("$TEST_FILE_PREFIX-local-$rngString")
            var fileCreated = false

            try {
                localGateway.createFile(testFile, mode = LocalGateway.Mode.NORMAL)

                fileCreated = localGateway.exists(testFile, mode = LocalGateway.Mode.NORMAL)

                if (fileCreated) {
                    log(TAG) { "Original targetPath is accessible $targetPath" }
                    return localPath
                } else {
                    log(TAG) { "Failed to create test file $testFile" }
                }
            } catch (e: IOException) {
                log(TAG, WARN) { "Couldn't create $testFile: ${e.asLog()}" }
            } finally {
                try {
                    if (fileCreated) localGateway.delete(testFile, mode = LocalGateway.Mode.NORMAL)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Clean up of $testFile failed: $e" }
                }
            }
        }

        // ADB
        targetPath.let { localPath ->
            if (!adbManager.canUseAdbNow()) return@let

            val localGateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

            val testFile = localPath.child("$TEST_FILE_PREFIX-adb-$rngString")
            var fileCreated = false

            try {
                localGateway.createFile(testFile, mode = LocalGateway.Mode.ADB)

                fileCreated = localGateway.exists(testFile, mode = LocalGateway.Mode.ADB)

                if (fileCreated) {
                    log(TAG) { "Original targetPath is accessible via ADB $targetPath" }
                    return localPath
                } else {
                    log(TAG) { "Failed to create test file via ADB $testFile" }
                }
            } catch (e: IOException) {
                log(TAG, WARN) { "Couldn't create with ADB $testFile: $e" }
            } finally {
                try {
                    if (fileCreated) localGateway.delete(testFile, mode = LocalGateway.Mode.ADB)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Clean up of $testFile with ADB failed: $e" }
                }
            }
        }

        // Root
        targetPath.let { localPath ->
            if (!rootManager.canUseRootNow()) return@let

            val localGateway = gatewaySwitch.getGateway(APath.PathType.LOCAL) as LocalGateway

            val testFile = localPath.child("$TEST_FILE_PREFIX-root-$rngString")
            var fileCreated = false

            try {
                localGateway.createFile(testFile, mode = LocalGateway.Mode.ROOT)

                fileCreated = localGateway.exists(testFile, mode = LocalGateway.Mode.ROOT)

                if (fileCreated) {
                    log(TAG) { "Original targetPath is accessible via ROOT $targetPath" }
                    return localPath
                } else {
                    log(TAG) { "Failed to create test file via ROOT $testFile" }
                }
            } catch (e: IOException) {
                log(TAG, WARN) { "Couldn't create with ROOT $testFile: $e" }
            } finally {
                try {
                    if (fileCreated) localGateway.delete(testFile, mode = LocalGateway.Mode.ROOT)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Clean up of $testFile with ROOT failed: $e" }
                }
            }
        }

        // SAF
        log(TAG) { "$targetPath wasn't accessible trying SAF mapping..." }
        pathMapper.toSAFPath(targetPath)?.let { safPath ->
            val safGateway = gatewaySwitch.getGateway(APath.PathType.SAF) as SAFGateway

            val testFile = safPath.child("$TEST_FILE_PREFIX-saf-$rngString")
            var fileCreated = false

            try {
                safGateway.createFile(testFile)

                fileCreated = safGateway.exists(testFile)

                if (fileCreated) {
                    log(TAG) { "Switching from $targetPath to $safPath" }
                    return safPath
                } else {
                    log(TAG) { "Failed to create test file via SAF $testFile" }
                }
            } catch (e: IOException) {
                log(TAG, WARN) { "Couldn't create $testFile: $e" }
            } finally {
                try {
                    if (fileCreated) safGateway.delete(testFile)
                } catch (e: Exception) {
                    log(TAG, ERROR) { "Clean up of $testFile with SAF failed: $e" }
                }
            }
        }

        return null
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: SdcardsModule): DataAreaModule
    }

    companion object {
        val TEST_PREFIX = "com.cleanerx.app-test-sd"
        val TEST_FILE_PREFIX = "$TEST_PREFIX-area-access"
        val TAG: String = logTag("DataArea", "Module", "Sdcard")
    }
}