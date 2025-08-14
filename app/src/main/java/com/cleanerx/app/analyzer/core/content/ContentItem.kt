package com.cleanerx.app.analyzer.core.content

import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.FileType

data class ContentItem(
    val path: APath,
    val lookup: APathLookup<*>?,
    val label: CaString = path.path.toCaString(),
    val itemSize: Long?,
    val type: FileType,
    val children: Collection<ContentItem> = emptySet(),
    val inaccessible: Boolean,
) {

    val size: Long? = when (type) {
        FileType.FILE -> itemSize
        FileType.DIRECTORY -> itemSize?.let { item ->
            item + children.sumOf { it.size ?: 0L }
        }

        else -> null
    }

    override fun toString(): String = if (Bugs.isTrace) {
        super.toString()
    } else {
        "ContentItem($path, $itemSize, $type, ${children.size} items, $inaccessible)"
    }

    companion object {
        fun fromInaccessible(path: APath, size: Long? = null): ContentItem = ContentItem(
            path = path,
            lookup = null,
            type = FileType.DIRECTORY,
            itemSize = size,
            inaccessible = true,
        )

        fun fromLookup(lookup: APathLookup<*>): ContentItem = ContentItem(
            path = lookup.lookedUp,
            lookup = lookup,
            itemSize = when (lookup.fileType) {
                FileType.FILE -> lookup.size
                else -> 4096L
            },
            type = lookup.fileType,
            inaccessible = false,
        )
    }
}