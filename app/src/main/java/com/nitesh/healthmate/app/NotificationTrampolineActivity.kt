package com.nitesh.healthmate.app

import android.app.Activity
import android.os.Bundle
import android.util.Log

/**
 * A transparent, no-UI Activity that intercepts taps on system-auto-generated
 * FCM notifications (background / killed state).
 *
 * **Why this exists:**
 * When the server sends an FCM message with a `notification` payload and the app is
 * in the background or killed, Android's system tray handler auto-generates a plain
 * notification — `onMessageReceived()` is never called, so our custom notification
 * builder with Accept/Reject buttons never runs.
 *
 * By setting this Activity as the FCM default click action (via manifest `<meta-data>`),
 * the system-generated notification opens this Activity on tap. This Activity then:
 * 1. Extracts title & body from the intent extras (FCM delivers `data` payload fields
 *    as intent extras when the user taps the notification).
 * 2. Re-posts a **custom themed notification** with Accept/Reject action buttons
 *    via [NotificationHelper].
 * 3. Immediately finishes itself (user sees no UI flash).
 *
 * **Important:** The server must send `notification` + `data` payloads (not notification-only)
 * for the data fields to survive in the intent extras.
 */
class NotificationTrampolineActivity : Activity() {

    companion object {
        private const val TAG = "NotifTrampoline"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val extras = intent.extras
            Log.d(TAG, "Trampoline launched with extras: ${extras?.keySet()?.joinToString()}")

            // FCM puts notification payload fields under these keys in the intent
            val title = extras?.getString("title")
                ?: extras?.getString("gcm.notification.title")
                ?: getString(com.nitesh.healthmate.R.string.app_name)

            val body = extras?.getString("body")
                ?: extras?.getString("gcm.notification.body")
                ?: ""

            if (body.isNotBlank()) {
                // Re-post a custom themed notification with Accept/Reject buttons
                NotificationHelper.showThemedNotification(this, title, body)
                Log.d(TAG, "Re-posted themed notification: title=$title")
            } else {
                Log.w(TAG, "No body found in intent extras — skipping re-post")
                // Still navigate to the app
                navigateToApp()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in trampoline", e)
        }

        // Always finish immediately — this Activity has no UI
        finish()
    }

    /**
     * Fallback: navigate to the main app entry point if no notification data is available.
     */
    private fun navigateToApp() {
        try {
            val intent = android.content.Intent(this, com.nitesh.healthmate.activities.LoginActivity::class.java).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to navigate to app", e)
        }
    }
}

