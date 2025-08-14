package com.cleanerx.app.common.files.local

import android.os.Parcelable
import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.APathLookupExtended
import com.cleanerx.app.common.files.Ownership
import com.cleanerx.app.common.files.Permissions
import kotlinx.parcelize.Parcelize

@Parcelize
data class LocalPathLookupExtended(
    val lookup: LocalPathLookup,
    override val ownership: Ownership?,
    override val permissions: Permissions?,
) : APathLookupExtended<LocalPath>, APathLookup<LocalPath> by lookup, Parcelable