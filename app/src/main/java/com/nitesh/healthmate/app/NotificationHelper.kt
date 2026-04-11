package com.nitesh.healthmate.app

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LoginActivity

/**
 * Centralized helper for building and posting themed HealthMate notifications
 * with Accept / Reject action buttons.
 *
 * Used by:
 * - [MyFirebaseMessagingService] for foreground & programmatic background notifications
 * - [NotificationTrampolineActivity] for re-posting system-auto-generated notifications
 *
 * This avoids duplicating notification-building logic across multiple classes.
 */
object NotificationHelper {

    private val CHANNEL_ID = HealthMateApplication.NOTIFICATION_CHANNEL_ID

    /**
     * Builds and posts a themed system notification with:
     * - Custom banner layout (RemoteViews) with Accept/Reject buttons
     * - BigTextStyle for expanded view
     * - App accent color and large icon
     * - Standard notification action buttons as fallback
     *
     * @param context Any context (Service, Activity, etc.)
     * @param title   Notification title
     * @param body    Notification body
     */
    fun showThemedNotification(context: Context, title: String, body: String) {
        HealthMateApplication.createNotificationChannel(context)

        val notificationId = System.currentTimeMillis().toInt()

        // ---- Content tap intent → open app ----
        val contentIntent = Intent(context, LoginActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        // ---- Accept action PendingIntent ----
        val acceptPendingIntent = buildActionPendingIntent(
            context, notificationId, NotificationActionReceiver.ACTION_ACCEPT
        )

        // ---- Reject action PendingIntent ----
        val rejectPendingIntent = buildActionPendingIntent(
            context, notificationId, NotificationActionReceiver.ACTION_REJECT
        )

        // ---- Custom RemoteViews banner layout ----
        val customBigView = RemoteViews(context.packageName, R.layout.notification_custom_banner).apply {
            setTextViewText(R.id.notif_title, title)
            setTextViewText(R.id.notif_body, body)
            setOnClickPendingIntent(R.id.notif_btn_accept, acceptPendingIntent)
            setOnClickPendingIntent(R.id.notif_btn_reject, rejectPendingIntent)
        }

        val largeIcon = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        val accentColor = ContextCompat.getColor(context, R.color.green)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setLargeIcon(largeIcon)
            .setContentTitle(title)
            .setContentText(body)
            // Use DecoratedCustomViewStyle so the system wraps our custom view
            // with standard notification chrome (small icon, timestamp, app name)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomBigContentView(customBigView)
            .setColor(accentColor)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(contentPendingIntent)
            // Standard action buttons as fallback (visible in collapsed view)
            .addAction(R.drawable.ic_stat_notification, "Accept", acceptPendingIntent)
            .addAction(R.drawable.ic_stat_notification, "Reject", rejectPendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
    }

    /**
     * Builds a [PendingIntent] that broadcasts to [NotificationActionReceiver]
     * with the given [action] and [notificationId].
     */
    private fun buildActionPendingIntent(
        context: Context,
        notificationId: Int,
        action: String
    ): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            putExtra(NotificationActionReceiver.EXTRA_ACTION, action)
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        // Use unique request code per action to avoid PendingIntent collision
        val requestCode = notificationId + action.hashCode()
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

