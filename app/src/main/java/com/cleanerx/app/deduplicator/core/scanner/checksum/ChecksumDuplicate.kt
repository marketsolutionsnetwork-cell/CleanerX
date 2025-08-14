package com.cleanerx.app.deduplicator.core.scanner.checksum

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.hashing.Hasher
import com.cleanerx.app.deduplicator.core.Duplicate

data class ChecksumDuplicate(
    override val lookup: APathLookup<*>,
    val hash: Hasher.Result,
) : Duplicate {

    override val type: Duplicate.Type
        get() = Duplicate.Type.CHECKSUM

    data class Group(
        override val duplicates: Set<ChecksumDuplicate>,
        override val identifier: Duplicate.Group.Id
    ) : Duplicate.Group {

        override val type: Duplicate.Type
            get() = Duplicate.Type.CHECKSUM

        val preview: APathLookup<*>
            get() = duplicates.first().lookup
    }
}