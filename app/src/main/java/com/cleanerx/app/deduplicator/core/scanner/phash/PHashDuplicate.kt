package com.cleanerx.app.deduplicator.core.scanner.phash

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.deduplicator.core.Duplicate
import com.cleanerx.app.deduplicator.core.scanner.phash.phash.PHasher

data class PHashDuplicate(
    override val lookup: APathLookup<*>,
    val hash: PHasher.Result,
    val similarity: Double,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.PHASH

    data class Group(
        override val identifier: Duplicate.Group.Id,
        override val duplicates: Set<PHashDuplicate>
    ) : Duplicate.Group {
        override val type: Duplicate.Type
            get() = Duplicate.Type.PHASH
    }
}