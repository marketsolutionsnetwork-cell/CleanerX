package com.cleanerx.app.exclusion.core.types

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.serialization.NameBasedPolyJsonAdapterFactory

sealed interface Exclusion {
    val id: ExclusionId

    val tags: Set<Tag>

    val label: CaString

    @JsonClass(generateAdapter = false)
    enum class Tag {
        @Json(name = "GENERAL") GENERAL,
        @Json(name = "CORPSEFINDER") CORPSEFINDER,
        @Json(name = "SYSTEMCLEANER") SYSTEMCLEANER,
        @Json(name = "APPCLEANER") APPCLEANER,
        @Json(name = "DEDUPLICATOR") DEDUPLICATOR,
    }

    interface Pkg : Exclusion {
        suspend fun match(candidate: com.cleanerx.app.common.pkgs.Pkg.Id): Boolean
    }

    interface Path : Exclusion {
        suspend fun match(candidate: APath): Boolean
    }

    companion object {
        val MOSHI_FACTORY: NameBasedPolyJsonAdapterFactory<Exclusion> =
            NameBasedPolyJsonAdapterFactory.of(Exclusion::class.java)
                .withSubtype(PkgExclusion::class.java, "pkgId")
                .withSubtype(PathExclusion::class.java, "path")
                .withSubtype(SegmentExclusion::class.java, "segments")
    }
}