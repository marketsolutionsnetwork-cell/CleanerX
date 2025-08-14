package com.cleanerx.app.common

import androidx.annotation.StringRes
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

class RootRequiredException(
    message: String,
    cause: Throwable? = null,
    @StringRes val errorMsgRes: Int = R.string.general_error_root_unavailable
) : IllegalStateException(message, cause), HasLocalizedError {

    override fun getLocalizedError() = LocalizedError(
        throwable = this,
        label = "RootRequiredException".toCaString(),
        description = errorMsgRes.toCaString()
    )
}