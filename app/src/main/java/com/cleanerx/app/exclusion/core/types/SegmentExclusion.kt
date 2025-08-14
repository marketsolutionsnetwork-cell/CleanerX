package com.cleanerx.app.exclusion.core.types

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.Segments
import com.cleanerx.app.common.files.containsSegments
import com.cleanerx.app.common.files.joinSegments

@JsonClass(generateAdapter = true)
data class SegmentExclusion(
    @Json(name = "segments") val segments: Segments,
    @Json(name = "allowPartial") val allowPartial: Boolean,
    @Json(name = "ignoreCase") val ignoreCase: Boolean,
    @Json(name = "tags") override val tags: Set<Exclusion.Tag> = setOf(Exclusion.Tag.GENERAL)
) : Exclusion.Path {

    override val id: ExclusionId
        get() = createId(segments)

    override val label: CaString
        get() = caString { segments.joinSegments() }

    override suspend fun match(candidate: APath): Boolean {
        val match = candidate.segments.containsSegments(
            other = this.segments,
            allowPartial = allowPartial,
            ignoreCase = ignoreCase,
        )
        if (match) log(TAG, VERBOSE) { "Exclusion match: $candidate <- $this " }
        return match
    }

    companion object {
        fun createId(segments: Segments): ExclusionId =
            "${SegmentExclusion::class.simpleName}-${segments.joinToString("/")}"

        private val TAG = logTag("Exclusion", "Segment")
    }
}
