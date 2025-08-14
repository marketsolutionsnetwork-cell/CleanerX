package com.cleanerx.app.common.pkgs.container

import android.content.pm.PackageInfo
import androidx.core.content.ContextCompat
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caDrawable
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.cache
import com.cleanerx.app.common.io.R
import com.cleanerx.app.common.pkgs.AKnownPkg
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.PermissionDetails
import com.cleanerx.app.common.pkgs.features.PkgInfo
import com.cleanerx.app.common.pkgs.getIcon2
import com.cleanerx.app.common.pkgs.getLabel2

data class PkgArchive(
    override val id: Pkg.Id,
    override val packageInfo: PackageInfo
) : PkgInfo, PermissionDetails {

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id)?.let { return@caString it }

        AKnownPkg.values
            .singleOrNull { it.id == id }
            ?.labelRes
            ?.let { return@caString context.getString(it) }

        id.name
    }.cache()

    override val icon: CaDrawable = caDrawable { context ->
        context.packageManager.getIcon2(id)?.let { return@caDrawable it }

        AKnownPkg.values
            .singleOrNull { it.id == id }
            ?.iconRes
            ?.let { ContextCompat.getDrawable(context, it) }
            ?.let { return@caDrawable it }

        ContextCompat.getDrawable(context, R.drawable.ic_default_app_icon_24)!!
    }.cache()
}