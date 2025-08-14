package com.cleanerx.app.deduplicator.core.arbiter.checks

import dagger.Reusable
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.forensics.FileForensics
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.arbiter.ArbiterCheck
import com.cleanerx.app.deduplicator.core.arbiter.ArbiterCriterium
import javax.inject.Inject

@Reusable
class LocationCheck @Inject constructor(
    private val forensics: FileForensics,
) : ArbiterCheck {

    suspend fun favorite(before: List<Duplicate>, criterium: ArbiterCriterium.Location): List<Duplicate> {
        val withAreaInfo = before.map { dupe ->
            val areaInfo = forensics.identifyArea(dupe.path)
            if (areaInfo != null) {
                if (Bugs.isTrace) log(TAG, VERBOSE) { "${areaInfo.dataArea.type} - ${dupe.path}" }
            } else {
                log(TAG, WARN) { "Failed to determine area for $dupe" }

            }
            dupe to areaInfo
        }

        val sorted = when (criterium.mode) {
            ArbiterCriterium.Location.Mode.PREFER_PRIMARY -> withAreaInfo.sortedByDescending {
                it.second?.dataArea?.flags?.contains(DataArea.Flag.PRIMARY) == true
            }

            ArbiterCriterium.Location.Mode.PREFER_SECONDARY -> withAreaInfo.sortedByDescending {
                it.second?.dataArea?.flags?.contains(DataArea.Flag.PRIMARY) == false
            }
        }

        return sorted.map { it.first }
    }

    companion object {
        private val TAG = logTag("Deduplicator", "Arbiter", "LocationCheck")
    }
}