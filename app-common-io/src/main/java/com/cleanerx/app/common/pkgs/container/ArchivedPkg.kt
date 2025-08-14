package com.cleanerx.app.common.pkgs.container

import android.content.pm.PackageInfo
import androidx.appcompat.content.res.AppCompatResources
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caDrawable
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.cache
import com.cleanerx.app.common.io.R
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.InstallDetails
import com.cleanerx.app.common.pkgs.features.Installed
import com.cleanerx.app.common.pkgs.features.InstallerInfo
import com.cleanerx.app.common.pkgs.getIcon2
import com.cleanerx.app.common.pkgs.getLabel2
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.user.UserHandle2

data class ArchivedPkg(
    override val packageInfo: PackageInfo,
    override val userHandle: UserHandle2,
    override val installerInfo: InstallerInfo,
) : Installed, InstallDetails {

    override val id: Pkg.Id
        get() = packageInfo.packageName.toPkgId()

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id) ?: id.name
    }.cache()

    override val icon: CaDrawable = caDrawable { context ->
        context.packageManager.getIcon2(id) ?: AppCompatResources.getDrawable(context, R.drawable.ic_archive_24)!!
    }.cache()

    override val isEnabled: Boolean
        get() = false

    override fun toString(): String = "ArchivedPkg(packageName=$packageName)"
}