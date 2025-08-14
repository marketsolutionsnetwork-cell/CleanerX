package com.cleanerx.app.common.ipc

import android.os.DeadObjectException
import com.cleanerx.app.common.R
import com.cleanerx.app.common.ca.caString
import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError
import com.cleanerx.app.common.error.getStackTracePeek

class ServiceConnectionLostException(
    override val cause: DeadObjectException
) : Exception(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.general_error_ipc_deadobject_title.toCaString(),
        description = caString {
            var message = it.getString(R.string.general_error_ipc_deadobject_description)
            message += "\n\n"
            message += cause.getStackTracePeek()
            message
        }
    )

}