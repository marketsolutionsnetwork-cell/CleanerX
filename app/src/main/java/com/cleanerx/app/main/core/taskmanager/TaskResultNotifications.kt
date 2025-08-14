package com.cleanerx.app.main.core.taskmanager

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import com.cleanerx.app.R
import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.notifications.PendingIntentCompat
import com.cleanerx.app.main.core.SDMTool
import com.cleanerx.app.main.core.labelRes
import com.cleanerx.app.main.ui.MainActivity
import javax.inject.Inject


class TaskResultNotifications @Inject constructor(
    @ApplicationContext private val context: Context,
    notificationManager: NotificationManager,
) {

    private val builder: NotificationCompat.Builder

    init {
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.tasks_activity_notification_channel_label),
            NotificationManager.IMPORTANCE_DEFAULT
        ).run { notificationManager.createNotificationChannel(this) }

        val openIntent = Intent(context, MainActivity::class.java)
        val openPi = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntentCompat.FLAG_IMMUTABLE
        )

        builder = NotificationCompat.Builder(context, CHANNEL_ID).apply {
            setChannelId(CHANNEL_ID)
            setContentIntent(openPi)
            priority = NotificationCompat.PRIORITY_LOW
            setSmallIcon(R.drawable.ic_notification_maid_happy_24)
            setOngoing(true)
            setContentTitle(context.getString(com.cleanerx.app.common.R.string.app_name))
            setContentText(context.getString(com.cleanerx.app.common.R.string.general_progress_loading))
            setSubText(context.getString(R.string.tasks_result_subtext))
        }
    }

    fun getBuilder(result: SDMTool.Task.Result): NotificationCompat.Builder = builder.apply {
        setContentTitle(context.getString(result.type.labelRes))

        setContentText(result.primaryInfo.get(context))
        log(TAG, VERBOSE) { "updatingNotification(): $result" }
    }

    fun getNotification(result: SDMTool.Task.Result): Notification = getBuilder(result).build()

    companion object {
        val TAG = logTag("TaskManager", "Notifications", "Result")
        private val CHANNEL_ID = "${BuildConfigWrap.APPLICATION_ID}.notification.channel.taskmanager.result"
        internal const val NOTIFICATION_ID_BASE = 1000
    }
}
