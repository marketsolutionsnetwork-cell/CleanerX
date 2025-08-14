package com.cleanerx.app.common.pkgs

import com.cleanerx.app.common.ca.toCaString
import com.cleanerx.app.common.error.HasLocalizedError
import com.cleanerx.app.common.error.LocalizedError

class InvalidPkgInventoryException(
    override val message: String
) : IllegalStateException(), HasLocalizedError {

    override fun getLocalizedError(): LocalizedError = LocalizedError(
        throwable = this,
        label = R.string.pkgrepo_invalid_inventory_error_title.toCaString(),
        description = R.string.pkgrepo_invalid_inventory_error_description.toCaString(),
    )
}