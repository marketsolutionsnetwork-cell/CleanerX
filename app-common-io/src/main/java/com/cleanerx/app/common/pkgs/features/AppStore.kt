package com.cleanerx.app.common.pkgs.features

import com.cleanerx.app.common.pkgs.Pkg

interface AppStore : Pkg {

    val urlGenerator: ((Pkg.Id) -> String)?
        get() = null
}