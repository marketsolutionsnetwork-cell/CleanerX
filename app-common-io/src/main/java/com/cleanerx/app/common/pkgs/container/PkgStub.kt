package com.cleanerx.app.common.pkgs.container

import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.pkgs.Pkg

data class PkgStub(override val id: Pkg.Id) : Pkg {
    override val label: CaString?
        get() = null
    override val icon: CaDrawable?
        get() = null
}

fun Pkg.Id.toStub(): PkgStub = PkgStub(this)
