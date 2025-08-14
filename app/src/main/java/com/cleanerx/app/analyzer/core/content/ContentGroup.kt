package com.cleanerx.app.analyzer.core.content

import android.os.Parcelable
import com.cleanerx.app.common.ca.CaString
import kotlinx.parcelize.Parcelize
import java.util.UUID

data class ContentGroup(
    val id: Id = Id(),
    val label: CaString?,
    val contents: Collection<ContentItem> = emptyList(),
) {

    val groupSize: Long
        get() = contents.sumOf { it.size ?: 0L }

    @Parcelize
    data class Id(val value: String = UUID.randomUUID().toString()) : Parcelable
}
