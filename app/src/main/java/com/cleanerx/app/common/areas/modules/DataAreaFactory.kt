package com.cleanerx.app.common.areas.modules

import dagger.Reusable
import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.BuildConfigWrap.BuildType.RELEASE
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.debug.logging.Logging.Priority.ERROR
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.pkgs.pkgops.PkgOps
import com.cleanerx.app.common.sharedresource.closeAll
import com.cleanerx.app.common.shell.ShellOps
import javax.inject.Inject

@Reusable
class DataAreaFactory @Inject constructor(
    private val pkgOps: PkgOps,
    private val gatewaySwitch: GatewaySwitch,
    private val shellOps: ShellOps,
    private val areaModules: Set<@JvmSuppressWildcards DataAreaModule>,
) {

    suspend fun build(): Collection<DataArea> {
        log(TAG) { "build()" }
        val leases = setOf(pkgOps, gatewaySwitch, shellOps).map { it.sharedResource.get() }

        val firstPass = areaModules.map { it.firstPass() }.flatten()
        log(TAG, VERBOSE) { "build(): First pass: ${firstPass.joinToString("\n")}" }

        val secondPass = areaModules.map { it.secondPass(firstPass) }.flatten()
        log(TAG, VERBOSE) { "build(): Second pass:\n${secondPass.joinToString("\n")}" }

        leases.closeAll()

        val newAreas = (firstPass + secondPass).toSet()
        if (firstPass.size + secondPass.size != newAreas.size) {
            log(TAG, WARN) { "build(): Cleaned areas: ${newAreas.joinToString("\n")}" }
        }

        if (BuildConfigWrap.BUILD_TYPE != RELEASE && firstPass.size + secondPass.size != newAreas.size) {
            log(TAG, WARN) { "First pass: $firstPass" }
            log(TAG, WARN) { "Second pass: $secondPass" }
            log(TAG, WARN) { "Final areas: $newAreas" }
            throw IllegalStateException("Duplicate data areas")
        }

        if (BuildConfigWrap.BUILD_TYPE != RELEASE && newAreas.map { it.path }.toSet().size != newAreas.size) {
            log(TAG, WARN) { "Final areas: $newAreas" }
            throw IllegalStateException("Duplicate data areas with overlapping paths")
        }

        if (newAreas.isEmpty()) {
            log(TAG, ERROR) { "No accessible data areas detected!" }
        } else {
            log(TAG, INFO) { "Accessible data areas:\n${newAreas.joinToString("\n")}" }
        }

        return newAreas
    }

    companion object {
        private val TAG = logTag("DataArea", "Factory")
    }
}