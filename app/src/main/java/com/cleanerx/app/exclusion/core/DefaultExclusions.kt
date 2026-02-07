package com.cleanerx.app.exclusion.core

import dagger.Reusable
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.Logging.Priority.INFO
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.local.LocalPath
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.exclusion.core.types.DefaultExclusion
import com.cleanerx.app.exclusion.core.types.Exclusion
import com.cleanerx.app.exclusion.core.types.ExclusionId
import com.cleanerx.app.exclusion.core.types.PathExclusion
import com.cleanerx.app.exclusion.core.types.PkgExclusion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@Reusable
class DefaultExclusions @Inject constructor(
    private val exclusionSettings: ExclusionSettings,
) {
    // Due to a bug before v0.23.3-beta0, some of the user exclusions can be inside the removedDefaultExclusions
    // These are just the strings IDs though and shouldn't cause any issue
    // Downstream we don't combine removed defaults and user exclusions
    val exclusions: Flow<Collection<DefaultExclusion>> = exclusionSettings.removedDefaultExclusions.flow
        .onEach { log(TAG, INFO) { "Removed default exclusions are: $it" } }
        .map { removed -> DATA.filter { !removed.contains(it.id) } }

    suspend fun reset() {
        log(TAG) { "reset()" }
        exclusionSettings.removedDefaultExclusions.value(emptySet())
    }

    suspend fun remove(ids: Set<ExclusionId>) {
        log(TAG) { "remove($ids)" }
        exclusionSettings.removedDefaultExclusions.update { it + ids }
    }

    companion object {
        private val TAG = logTag("Exclusion", "Defaults")

        private val DATA = mutableSetOf(
            DefaultExclusion(
                "https://github.com/marketsolutionsnetwork-cell/CleanerX/issues/618",
                PkgExclusion("com.starfinanz.mobile.android.pushtan".toPkgId(), setOf(Exclusion.Tag.APPCLEANER)),
            ),
            DefaultExclusion(
                "https://github.com/marketsolutionsnetwork-cell/CleanerX/issues/618",
                PkgExclusion("de.zollsoft.impfapp".toPkgId(), setOf(Exclusion.Tag.APPCLEANER)),
            ),
            DefaultExclusion(
                "https://github.com/marketsolutionsnetwork-cell/CleanerX/issues/1331",
                PathExclusion(LocalPath.build("data", "rootfs"), setOf(Exclusion.Tag.SYSTEMCLEANER)),
            ),
        )
    }
}