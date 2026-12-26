package com.callbackdev.passo.core.tracking

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.callbackdev.passo.core.domain.backup.CopyFailureReason

/**
 * The one thing the automatic copy ever says by itself: that it stopped (docs/adr/0017-automatic-copy.md).
 * On a quiet channel of its own, made the day it is first needed. A copy that worked is in Settings.
 */
internal class BackupNotifications(private val context: Context) {
    fun stopped(reason: CopyFailureReason) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.backup_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply { description = context.getString(R.string.backup_channel_description) },
        )
        NotificationManagerCompat.from(context).notify(ID, build(reason))
    }

    fun build(reason: CopyFailureReason): Notification {
        val text = context.getString(
            when (reason) {
                CopyFailureReason.FOLDER_LOST -> R.string.backup_stopped_folder
                CopyFailureReason.NOT_WRITTEN -> R.string.backup_stopped_write
            },
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_steps)
            .setContentTitle(context.getString(R.string.backup_stopped_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(
                context.openAppIntent(DoorRequest.BACKUP) { putExtra(AppDoors.EXTRA_OPEN_SETTINGS, true) },
            )
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .build()
    }

    fun cancel() {
        NotificationManagerCompat.from(context).cancel(ID)
    }

    private companion object {
        const val CHANNEL_ID = "backup"
        const val ID = 9
    }
}
