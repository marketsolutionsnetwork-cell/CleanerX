package com.cleanerx.app.appcleaner.core.forensics.filter

import dagger.Binds
import dagger.Module
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import com.cleanerx.app.appcleaner.core.AppCleanerSettings
import com.cleanerx.app.appcleaner.core.forensics.BaseExpendablesFilter
import com.cleanerx.app.appcleaner.core.forensics.ExpendablesFilter
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.areas.isPublic
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.Segments
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.storage.StorageEnvironment
import javax.inject.Inject
import javax.inject.Provider

@Reusable
class DefaultCachesPublicFilter @Inject constructor(
    environment: StorageEnvironment,
    private val gatewaySwitch: GatewaySwitch,
) : BaseExpendablesFilter() {

    private val cacheFolderPrefixes = environment.ourExternalCacheDirs.map { it.name }

    override suspend fun initialize() {
        log(TAG) { "initialize()" }
    }

    override suspend fun match(
        pkgId: Pkg.Id,
        target: APathLookup<APath>,
        areaType: DataArea.Type,
        pfpSegs: Segments
    ): ExpendablesFilter.Match? {
        if (pfpSegs.isNotEmpty() && IGNORED_FILES.contains(pfpSegs[pfpSegs.size - 1])) return null

        if (!areaType.isPublic) return null

        return if (pfpSegs.size >= 3 && cacheFolderPrefixes.contains(pfpSegs[1])) {
            target.toDeletionMatch()
        } else {
            null
        }
    }

    override suspend fun process(
        targets: Collection<ExpendablesFilter.Match>,
        allMatches: Collection<ExpendablesFilter.Match>
    ): ExpendablesFilter.ProcessResult {
        return deleteAll(
            targets.map { it as ExpendablesFilter.Match.Deletion },
            gatewaySwitch,
            allMatches
        )
    }

    @Reusable
    class Factory @Inject constructor(
        private val settings: AppCleanerSettings,
        private val filterProvider: Provider<DefaultCachesPublicFilter>
    ) : ExpendablesFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterDefaultCachesPublicEnabled.value()
        override suspend fun create(): ExpendablesFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): ExpendablesFilter.Factory
    }

    companion object {
        private val TAG = logTag("AppCleaner", "Scanner", "Filter", "DefaultCaches", "Public")
        private val IGNORED_FILES: Collection<String> = listOf(
            ".nomedia"
        )
    }
}