package com.cleanerx.app.analyzer.core.storage.categories

import com.cleanerx.app.analyzer.core.content.ContentGroup
import com.cleanerx.app.common.storage.StorageId

data class SystemCategory(
    override val storageId: StorageId,
    override val groups: Collection<ContentGroup>,
    val spaceUsedOverride: Long? = null,
) : ContentCategory {
    override val spaceUsed: Long
        get() = spaceUsedOverride ?: groups.sumOf { it.groupSize }
}