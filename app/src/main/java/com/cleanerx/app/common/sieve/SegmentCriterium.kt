package com.cleanerx.app.common.sieve

import com.squareup.moshi.JsonClass
import com.squareup.moshi.adapters.PolymorphicJsonAdapterFactory
import com.cleanerx.app.common.files.Segments
import com.cleanerx.app.common.files.containsSegments
import com.cleanerx.app.common.files.endsWith
import com.cleanerx.app.common.files.isAncestorOf
import com.cleanerx.app.common.files.matches
import com.cleanerx.app.common.files.segmentContains
import com.cleanerx.app.common.files.startsWith
import com.cleanerx.app.common.files.toSegs
import kotlinx.parcelize.Parcelize


@JsonClass(generateAdapter = true)
@Parcelize
data class SegmentCriterium(
    val segments: Segments,
    override val mode: Mode,
) : SieveCriterium {

    constructor(rawSegments: String, mode: Mode) : this(rawSegments.toSegs(), mode)

    fun matchRaw(rawSegments: String) = match(rawSegments.toSegs())

    fun match(target: Segments): Boolean = when (mode) {
        is Mode.Ancestor -> segments.isAncestorOf(target, ignoreCase = mode.ignoreCase)
        is Mode.Start -> target.startsWith(segments, ignoreCase = mode.ignoreCase, allowPartial = mode.allowPartial)
        is Mode.End -> target.endsWith(segments, ignoreCase = mode.ignoreCase, allowPartial = mode.allowPartial)
        is Mode.Contain -> target.containsSegments(
            segments,
            allowPartial = mode.allowPartial,
            ignoreCase = mode.ignoreCase
        )

        is Mode.Equal -> target.matches(segments, ignoreCase = mode.ignoreCase)
        is Mode.Specific -> target.segmentContains(
            segment = segments.single(),
            index = mode.index,
            backwards = mode.backwards,
            allowPartial = mode.allowPartial,
            ignoreCase = mode.ignoreCase
        )
    }

    sealed interface Mode : SieveCriterium.Mode {

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class Ancestor(
            val ignoreCase: Boolean = true,
        ) : Mode

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class Start(
            val ignoreCase: Boolean = true,
            val allowPartial: Boolean = false,
        ) : Mode

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class Contain(
            val ignoreCase: Boolean = true,
            val allowPartial: Boolean = false,
        ) : Mode

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class End(
            val ignoreCase: Boolean = true,
            val allowPartial: Boolean = false,
        ) : Mode

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class Equal(
            val ignoreCase: Boolean = true,
        ) : Mode

        @JsonClass(generateAdapter = true)
        @Parcelize
        data class Specific(
            val index: Int,
            val backwards: Boolean = false,
            val ignoreCase: Boolean = true,
            val allowPartial: Boolean = false,
        ) : Mode
    }

    companion object {
        val MOSHI_ADAPTER_FACTORY = PolymorphicJsonAdapterFactory.of(Mode::class.java, "type")
            .withSubtype(Mode.Ancestor::class.java, "ANCESTOR")
            .withSubtype(Mode.Start::class.java, "START")
            .withSubtype(Mode.Contain::class.java, "CONTAIN")
            .withSubtype(Mode.End::class.java, "END")
            .withSubtype(Mode.Equal::class.java, "MATCH")!!
            .withSubtype(Mode.Specific::class.java, "SPECIFIC")!!
    }
}