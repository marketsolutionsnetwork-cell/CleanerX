package com.cleanerx.app.common.pkgs.container

import android.content.pm.PackageInfo
import androidx.appcompat.content.res.AppCompatResources
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caDrawable
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.cache
import com.cleanerx.app.common.io.R
import com.cleanerx.app.common.pkgs.features.ApiDetails
import com.cleanerx.app.common.pkgs.features.InstallDetails
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.features.InstallerInfo
import com.cleanerx.app.common.pkgs.features.PermissionDetails
import com.cleanerx.app.common.pkgs.features.SourceAvailable
import com.cleanerx.app.common.pkgs.getIcon2
import com.cleanerx.app.common.pkgs.getLabel2
import com.cleanerx.app.common.user.UserHandle2

data class NormalPkg(
    override val packageInfo: PackageInfo,
    override val installerInfo: InstallerInfo,
    override val userHandle: UserHandle2,
) : Installed, InstallDetails, SourceAvailable, PermissionDetails, ApiDetails {

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id)
            ?: id.name
    }.cache()

    override val icon: CaDrawable = caDrawable { context ->
        context.packageManager.getIcon2(id)
            ?: AppCompatResources.getDrawable(context, R.drawable.ic_default_app_icon_24)!!
    }.cache()

    override fun toString(): String = "NormalPkg(packageName=$packageName, userHandle=$userHandle)"
}