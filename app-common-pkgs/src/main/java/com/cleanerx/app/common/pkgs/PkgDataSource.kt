package com.cleanerx.app.common.pkgs

import com.cleanerx.app.common.pkgs.features.Installed

interface PkgDataSource {
    suspend fun getPkgs(): Collection<Installed>
}