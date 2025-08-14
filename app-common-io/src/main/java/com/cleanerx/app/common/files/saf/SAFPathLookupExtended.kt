package com.cleanerx.app.common.files.saf

import com.cleanerx.app.common.files.APathLookup
import com.cleanerx.app.common.files.APathLookupExtended
import com.cleanerx.app.common.files.Ownership
import com.cleanerx.app.common.files.Permissions

data class SAFPathLookupExtended(
    val lookup: SAFPathLookup,
) : APathLookupExtended<SAFPath>, APathLookup<SAFPath> by lookup {

    private val fstat by lazy { lookup.docFile.fstat() }
    override val ownership: Ownership? by lazy {
        fstat?.let { Ownership(it.st_uid.toLong(), it.st_gid.toLong()) }
    }
    override val permissions: Permissions? by lazy {
        fstat?.let { Permissions(it.st_mode) }
    }
}