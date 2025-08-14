package com.cleanerx.app.common.debug.recorder.ui

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.cleanerx.app.R
import com.cleanerx.app.common.SdmSeLinks
import com.cleanerx.app.common.WebpageTool

class RecorderConsentDialog(
    private val context: Context,
    private val webpageTool: WebpageTool
) {
    fun showDialog(onStartRecord: () -> Unit) {
        MaterialAlertDialogBuilder(context).apply {
            setTitle(R.string.support_debuglog_label)
            setMessage(R.string.settings_debuglog_explanation)
            setPositiveButton(R.string.debug_debuglog_record_action) { _, _ -> onStartRecord() }
            setNegativeButton(com.cleanerx.app.common.R.string.general_cancel_action) { _, _ -> }
            setNeutralButton(R.string.settings_privacy_policy_label) { _, _ ->
                webpageTool.open(SdmSeLinks.PRIVACY_POLICY)
            }
        }.show()
    }
}