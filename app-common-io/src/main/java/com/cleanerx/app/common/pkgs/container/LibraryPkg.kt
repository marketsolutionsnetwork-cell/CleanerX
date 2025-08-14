package com.cleanerx.app.common.pkgs.container

import android.annotation.SuppressLint
import android.content.pm.PackageInfo
import android.content.pm.SharedLibraryInfo
import androidx.appcompat.content.res.AppCompatResources
import com.cleanerx.app.common.ca.CaDrawable
import com.cleanerx.app.common.ca.CaString
import com.cleanerx.app.common.ca.caDrawable
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.cache
import com.cleanerx.app.common.files.APath
import com.cleanerx.app.common.hasApiLevel
import com.cleanerx.app.common.io.R
import com.cleanerx.app.common.pkgs.Pkg
import com.cleanerx.app.common.pkgs.features.PermissionDetails
import com.cleanerx.app.common.pkgs.features.SourceAvailable
import com.cleanerx.app.common.pkgs.getIcon2
import com.cleanerx.app.common.pkgs.getLabel2
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.user.UserHandle2

data class LibraryPkg(
    private val sharedLibraryInfo: SharedLibraryInfo,
    private val apkPath: APath,
    override val packageInfo: PackageInfo,
    override val userHandle: UserHandle2,
) : SourceAvailable, PermissionDetails {

    override val id: Pkg.Id
        get() {
            val rawId = if (versionCode == -1L) {
                sharedLibraryInfo.name
            } else {
                "${sharedLibraryInfo.name}_${versionCode}"
            }
            return rawId.toPkgId()
        }

    @get:SuppressLint("NewApi", "DEPRECATION")
    override val versionCode: Long
        get() = if (hasApiLevel(28)) {
            sharedLibraryInfo.longVersion
        } else {
            sharedLibraryInfo.version.toLong()
        }

    override val sourceDir: APath
        get() = apkPath

    override val label: CaString = caString { context ->
        context.packageManager.getLabel2(id)
            ?: sharedLibraryInfo.name
            ?: id.name
    }.cache()


    override fun <T> tryField(fieldName: String): T? {
        val field = SharedLibraryInfo::class.java.getDeclaredField(fieldName).apply {
            isAccessible = true
        }
        @Suppress("UNCHECKED_CAST")
        return field.get(sharedLibraryInfo) as? T
    }

    override val icon: CaDrawable = caDrawable { context ->
        context.packageManager.getIcon2(id)
            ?: AppCompatResources.getDrawable(context, R.drawable.ic_baseline_local_library_24)!!
    }.cache()


    override fun toString(): String = "LibraryPkg(packageName=$packageName, path=$apkPath)"
}