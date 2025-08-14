package com.cleanerx.app.analyzer.core.storage.categories

import com.cleanerx.app.analyzer.core.content.ContentGroup
import com.cleanerx.app.common.storage.StorageId

sealed interface ContentCategory {
    val storageId: StorageId
    val spaceUsed: Long
    val groups: Collection<ContentGroup>
}