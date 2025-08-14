package com.cleanerx.app.exclusion.core.types

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.isAncestorOf
import com.cleanerx.app.common.files.matches

@JsonClass(generateAdapter = true)
data class PathExclusion(
    @Json(name = "path") val path: APath,
    @Json(name = "tags") override val tags: Set<Exclusion.Tag> = setOf(Exclusion.Tag.GENERAL)
) : Exclusion.Path {

    override val id: ExclusionId
        get() = createId(path)

    override val label: CaString
        get() = path.userReadablePath

    override suspend fun match(candidate: APath): Boolean {
        // path = dirA/dirB excludes dirA/dirB and dirA/dirB/file
        val match = candidate.matches(path) || path.isAncestorOf(candidate)
        if (match) log(TAG, VERBOSE) { "Exclusion match: $candidate <- $this " }
        return match
    }

    companion object {
        fun createId(path: APath): ExclusionId = "${PathExclusion::class.simpleName}-${path.path}"
        private val TAG = logTag("Exclusion", "Path")

    }
}
