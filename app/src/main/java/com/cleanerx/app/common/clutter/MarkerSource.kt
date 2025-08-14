package com.cleanerx.app.common.clutter

import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.pkgs.Pkg

interface MarkerSource {
    suspend fun getMarkerForLocation(areaType: DataArea.Type): Collection<Marker>
    suspend fun getMarkerForPkg(pkgId: Pkg.Id): Collection<Marker>
    suspend fun match(areaType: DataArea.Type, prefixFreeBasePath: List<String>): Collection<Marker.Match>
}