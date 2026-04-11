package com.nitesh.healthmate.app

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast

/**
 * BroadcastReceiver that handles notification action button clicks
 * (Accept / Reject) from system notifications.
 *
 * Each action carries:
 * - [EXTRA_ACTION] — either [ACTION_ACCEPT] or [ACTION_REJECT]
 * - [EXTRA_NOTIFICATION_ID] — the notification ID to dismiss after handling
 */
class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NotifActionReceiver"

        const val EXTRA_ACTION = "notification_action"
        const val EXTRA_NOTIFICATION_ID = "notification_id"

        const val ACTION_ACCEPT = "accept"
        const val ACTION_REJECT = "reject"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra(EXTRA_ACTION) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)

        Log.d(TAG, "Notification action received: $action, notificationId=$notificationId")

        // Dismiss the notification
        if (notificationId != -1) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(notificationId)
        }

        // Show Toast on the main thread
        val message = when (action) {
            ACTION_ACCEPT -> "Accepted"
            ACTION_REJECT -> "Rejected"
            else -> return
        }

        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}

