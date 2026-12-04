package com.alif.app.ml.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import com.alif.app.resources.Res
import com.alif.app.resources.voice_setup_notification_channel
import com.alif.app.resources.voice_setup_notification_ready_body
import com.alif.app.resources.voice_setup_pause
import com.alif.app.resources.voice_setup_progress
import com.alif.app.resources.voice_setup_title_downloading
import com.alif.app.resources.voice_setup_title_ready
import com.alif.app.resources.voice_setup_title_verifying
import org.jetbrains.compose.resources.getString

/** The download's foreground notification (progress bar + Pause) and the "Noor is ready" note at the end. */
class ModelDownloadNotifications(private val context: Context) {
    private val manager: NotificationManager = context.getSystemService(NotificationManager::class.java)

    suspend fun progress(bytesDone: Long, bytesTotal: Long, pause: PendingIntent): Notification = builder()
        .setContentTitle(getString(Res.string.voice_setup_title_downloading))
        .setContentText(getString(Res.string.voice_setup_progress, bytesDone.toWholeMb(), bytesTotal.toWholeMb()))
        .setProgress(PERCENT, percentOf(bytesDone, bytesTotal), bytesTotal <= 0)
        .addAction(0, getString(Res.string.voice_setup_pause), pause)
        .setOngoing(true)
        .build()

    suspend fun verifying(): Notification = builder()
        .setContentTitle(getString(Res.string.voice_setup_title_verifying))
        .setProgress(PERCENT, PERCENT, true)
        .setOngoing(true)
        .build()

    fun update(notification: Notification) = manager.notify(PROGRESS_ID, notification)

    suspend fun showReady() = manager.notify(
        READY_ID,
        builder()
            .setContentTitle(getString(Res.string.voice_setup_title_ready))
            .setContentText(getString(Res.string.voice_setup_notification_ready_body))
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setAutoCancel(true)
            .build(),
    )

    private suspend fun builder(): NotificationCompat.Builder {
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(Res.string.voice_setup_notification_channel), NotificationManager.IMPORTANCE_LOW),
        )
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(openApp())
    }

    private fun openApp(): PendingIntent? = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
        PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        const val PROGRESS_ID = 4_201
        private const val READY_ID = 4_202
        private const val CHANNEL_ID = "model_download"
        private const val PERCENT = 100
        private const val BYTES_PER_MB = 1_000_000L

        private fun Long.toWholeMb(): Int = (this / BYTES_PER_MB).toInt()
        private fun percentOf(done: Long, total: Long): Int = if (total > 0) (done * PERCENT / total).toInt() else 0
    }
}
