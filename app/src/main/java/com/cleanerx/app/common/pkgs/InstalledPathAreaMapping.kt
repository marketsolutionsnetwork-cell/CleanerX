package com.cleanerx.app.common.pkgs

import com.cleanerx.app.common.areas.DataArea
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.pkgs.features.Installed

fun Installed.getPrivateDataDirs(areas: Collection<DataArea>): Collection<APath> {
    val privateAreas = areas
        .filter { it.type == DataArea.Type.PRIVATE_DATA }
        .filter { it.userHandle == userHandle }

    if (privateAreas.isEmpty()) log(WARN) { "No PRIVATE_DATA areas provided" }

    return privateAreas.map { it.path.child(packageName) }
}