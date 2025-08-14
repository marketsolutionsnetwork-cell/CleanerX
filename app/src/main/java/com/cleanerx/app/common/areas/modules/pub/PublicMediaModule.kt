package com.cleanerx.app.common.areas.modules.pub

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.modules.DataAreaModule
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.asLog
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.device.DeviceDetective
import com.cleanerx.app.common.device.RomType
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.canRead
import com.cleanerx.app.common.files.canWrite
import com.cleanerx.app.common.files.listFiles
import com.cleanerx.app.common.files.lookup
import com.cleanerx.app.common.storage.StorageEnvironment
import com.cleanerx.app.common.user.UserManager2
import java.io.IOException
import javax.inject.Inject

@Reusable
class PublicMediaModule @Inject constructor(
    private val gatewaySwitch: GatewaySwitch,
    private val deviceDetective: DeviceDetective,
    private val storageEnv: StorageEnvironment,
    private val userManager2: UserManager2,
) : DataAreaModule {

    override suspend fun secondPass(firstPass: Collection<DataArea>): Collection<DataArea> {
        val areas = mutableSetOf<DataArea>()

        val sdcardAreas = firstPass.filter { it.type == DataArea.Type.SDCARD }.toMutableSet()

        sdcardAreas
            .map { parentArea ->
                parentArea to parentArea.path.child("Android", "media")
            }
            .filter { (area, path) ->
                if (!path.canRead(gatewaySwitch)) {
                    log(TAG) { "Can't read $area" }
                    return@filter false
                }

                try {
                    path.lookup(gatewaySwitch)
                } catch (e: IOException) {
                    log(TAG, ERROR) { "Failed lookup() for $area: ${e.asLog()}" }
                    return@filter false
                }

                try {
                    path.listFiles(gatewaySwitch)
                } catch (e: IOException) {
                    log(TAG, ERROR) { "Failed listFiles() for $area: ${e.asLog()}" }
                    return@filter false
                }

                true
            }
            .map { (parentArea, path) ->
                DataArea(
                    type = DataArea.Type.PUBLIC_MEDIA,
                    path = path,
                    flags = parentArea.flags,
                    userHandle = parentArea.userHandle,
                )
            }
            .run { areas.addAll(this) }

        if (sdcardAreas.isEmpty() && deviceDetective.getROMType() == RomType.ANDROID_TV) {
            log(TAG, INFO) { "AndroidTV: Restricted access. Trying manual data area creation." }
            userManager2.allUsers()
                .map { profile ->
                    storageEnv.getPublicStorage(profile.handle).map {
                        profile to it.child("Android", "media")
                    }
                }
                .flatten()
                .filter { (_, path) ->
                    val canRead = path.canWrite(gatewaySwitch)
                    if (!canRead) log(TAG) { "Can't write $path" }
                    canRead
                }
                .map { (profile, path) ->
                    DataArea(
                        type = DataArea.Type.PUBLIC_MEDIA,
                        path = path,
                        userHandle = profile.handle,
                    )
                }
                .run { areas.addAll(this) }
        }

        log(TAG, VERBOSE) { "secondPass(): $areas" }

        return areas
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: PublicMediaModule): DataAreaModule
    }

    companion object {
        val TAG: String = logTag("DataArea", "Module", "Public", "Media")
    }
}