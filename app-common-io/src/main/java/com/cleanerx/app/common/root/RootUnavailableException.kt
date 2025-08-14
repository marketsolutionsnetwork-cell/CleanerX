package com.cleanerx.app.common.root

import androidx.annotation.StringRes
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

class RootUnavailableException @JvmOverloads constructor(
    message: String? = null,
    cause: Throwable? = null,
    @StringRes val errorMsgRes: Int = com.cleanerx.app.common.R.string.general_error_root_unavailable
) : RootException(message = message, cause = cause), HasLocalizedError {

    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = "RootUnavailableException".toCaString(),
        description = errorMsgRes.toCaString()
    )
}