package com.cleanerx.app.exclusion.core.types

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.getLabel2

@JsonClass(generateAdapter = true)
data class PkgExclusion(
    @Json(name = "pkgId") val pkgId: Pkg.Id,
    @Json(name = "tags") override val tags: Set<Exclusion.Tag> = setOf(Exclusion.Tag.GENERAL)
) : Exclusion.Pkg {

    override val id: ExclusionId
        get() = createId(pkgId)

    override val label: CaString
        get() = caString { it.packageManager.getLabel2(pkgId) ?: pkgId.name }

    override suspend fun match(candidate: Pkg.Id): Boolean {
        val match = pkgId == candidate
        if (match) log(TAG, VERBOSE) { "Exclusion match: $candidate <- $this " }
        return match
    }

    companion object {
        fun createId(pkgId: Pkg.Id): ExclusionId = "${PkgExclusion::class.simpleName}-${pkgId.name}"
        private val TAG = logTag("Exclusion", "Pkg")
    }
}
