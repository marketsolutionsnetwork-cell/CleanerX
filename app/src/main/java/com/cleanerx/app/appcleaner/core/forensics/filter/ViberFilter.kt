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
import com.cleanerx.app.appcleaner.core.forensics.sieves.DynamicAppSieve2
import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.datastore.value
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.GatewaySwitch
import com.cleanerx.app.common.files.Segments
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.sieve.NameCriterium
import com.cleanerx.app.common.sieve.SegmentCriterium
import javax.inject.Inject
import javax.inject.Provider

@Reusable
class ViberFilter @Inject constructor(
    private val dynamicSieveFactory: DynamicAppSieve2.Factory,
    private val gatewaySwitch: GatewaySwitch,
) : BaseExpendablesFilter() {

    private lateinit var sieve: DynamicAppSieve2

    override suspend fun initialize() {
        log(TAG) { "initialize()" }
        val config = DynamicAppSieve2.MatchConfig(
            pkgNames = setOf("com.viber.voip".toPkgId()),
            areaTypes = setOf(DataArea.Type.PUBLIC_DATA),
            pfpCriteria = setOf(
                SegmentCriterium("com.viber.voip/files/.converted_gifs", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.converted_videos", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.import", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.image", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.video", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.gif", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.ptt", SegmentCriterium.Mode.Ancestor()),
                SegmentCriterium("com.viber.voip/files/.vptt", SegmentCriterium.Mode.Ancestor()),
            ),
            pfpExclusions = setOf(NameCriterium(".nomedia", mode = NameCriterium.Mode.Equal())),
        )

        sieve = dynamicSieveFactory.create(setOf(config))
    }

    override suspend fun match(
        pkgId: Pkg.Id,
        target: APathLookup<APath>,
        areaType: DataArea.Type,
        pfpSegs: Segments
    ): ExpendablesFilter.Match? = if (pfpSegs.isNotEmpty() && sieve.matches(pkgId, target, areaType, pfpSegs)) {
        target.toDeletionMatch()
    } else {
        null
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
        private val filterProvider: Provider<ViberFilter>
    ) : ExpendablesFilter.Factory {
        override suspend fun isEnabled(): Boolean = settings.filterViberEnabled.value()
        override suspend fun create(): ExpendablesFilter = filterProvider.get()
    }

    @InstallIn(SingletonComponent::class)
    @Module
    abstract class DIM {
        @Binds @IntoSet abstract fun mod(mod: Factory): ExpendablesFilter.Factory
    }

    companion object {
        private val TAG = logTag("AppCleaner", "Scanner", "Filter", "Viber")
    }
}