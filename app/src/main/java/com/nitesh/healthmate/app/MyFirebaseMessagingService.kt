package com.nitesh.healthmate.app

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nitesh.healthmate.R
import com.nitesh.healthmate.common.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Firebase Cloud Messaging service for HealthMate.
 *
 * Responsibilities:
 * 1. **onNewToken** — When the FCM token refreshes, update Firestore for hospital users.
 * 2. **onMessageReceived** — Route incoming push notifications:
 *    - **Foreground** → show a themed in-app dialog with Accept/Reject actions.
 *    - **Background / killed** → post a themed system notification with Accept/Reject actions
 *      via [NotificationHelper].
 *
 * **Background / killed state caveat:**
 * When the server sends a `notification` payload, Android auto-generates a plain notification
 * in background/killed state and `onMessageReceived` is NOT called. To handle this:
 * - [NotificationTrampolineActivity] intercepts the tap on the auto-generated notification
 *   and re-posts a themed notification with Accept/Reject buttons.
 * - If the server sends data-only payloads, `onMessageReceived` IS called in all states,
 *   and this service handles it directly.
 *
 * Foreground detection is delegated to [AppLifecycleObserver] which is registered
 * via [HealthMateApplication] using `ProcessLifecycleOwner`.
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCM_Service"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // -------------------------------------------------------------------------
    // Token refresh
    // -------------------------------------------------------------------------

    /**
     * Called when the FCM registration token is initially generated or refreshed.
     *
     * If the current session belongs to a hospital user, the token is persisted
     * to Firestore via [FcmTokenRepository].
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token refreshed: $token")

        val session = SessionManager.getInstance(applicationContext)
        val userId = session.getUserId()
        val userType = session.getUserType()

        if (userId != null && userType?.lowercase() == "hospital") {
            serviceScope.launch {
                try {
                    FcmTokenRepository().saveFcmToken(userId, token)
                    Log.d(TAG, "Refreshed FCM token saved for userId=$userId")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to save refreshed FCM token", e)
                }
            }
        } else {
            Log.d(TAG, "Skipping Firestore update — user is not a hospital or not logged in")
        }
    }

    // -------------------------------------------------------------------------
    // Message received
    // -------------------------------------------------------------------------

    /**
     * Called when a push message is received while the app process is alive.
     *
     * For **notification payloads**: only called when the app is in the foreground.
     * For **data-only payloads**: called in ALL states (foreground, background, killed).
     *
     * Extracts title and body from either the notification payload or the data payload,
     * then routes to the appropriate display method based on foreground state.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Message received from: ${remoteMessage.from}")
        Log.d(TAG, "Notification payload: ${remoteMessage.notification}")
        Log.d(TAG, "Data payload: ${remoteMessage.data}")

        // Extract title & body — prefer notification payload, fall back to data payload
        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: getString(R.string.app_name)
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"]
            ?: ""

        if (body.isBlank()) {
            Log.w(TAG, "Empty notification body — ignoring message")
            return
        }

        if (AppLifecycleObserver.isAppInForeground) {
            showForegroundDialog(title, body)
        } else {
            // Post the themed notification with Accept/Reject action buttons
            NotificationHelper.showThemedNotification(this, title, body)
        }
    }

    // -------------------------------------------------------------------------
    // Foreground — themed in-app dialog with Accept / Reject
    // -------------------------------------------------------------------------

    /**
     * Shows a themed custom dialog on the current foreground Activity with
     * Accept and Reject action buttons.
     *
     * Uses the real Activity reference from [AppLifecycleObserver.currentActivity]
     * so no `SYSTEM_ALERT_WINDOW` permission is required. If the Activity reference
     * is unavailable or finished, falls back to a system notification.
     */
    private fun showForegroundDialog(title: String, body: String) {
        Handler(Looper.getMainLooper()).post {
            try {
                val activity = AppLifecycleObserver.currentActivity
                if (activity == null || activity.isFinishing || activity.isDestroyed) {
                    Log.d(TAG, "No active Activity — falling back to system notification")
                    NotificationHelper.showThemedNotification(this, title, body)
                    return@post
                }

                val dialogView = LayoutInflater.from(activity)
                    .inflate(R.layout.dialog_notification, null)

                dialogView.findViewById<TextView>(R.id.dialog_title).text = title
                dialogView.findViewById<TextView>(R.id.dialog_body).text = body

                val dialog = androidx.appcompat.app.AlertDialog.Builder(activity)
                    .setView(dialogView)
                    .setCancelable(true)
                    .create()

                // Transparent background so our rounded drawable is visible
                dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

                dialogView.findViewById<MaterialButton>(R.id.btn_accept).setOnClickListener {
                    Toast.makeText(activity, "Accepted", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }

                dialogView.findViewById<MaterialButton>(R.id.btn_reject).setOnClickListener {
                    Toast.makeText(activity, "Rejected", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }

                dialog.show()
            } catch (e: Exception) {
                Log.w(TAG, "Could not show foreground dialog, falling back to notification", e)
                NotificationHelper.showThemedNotification(this, title, body)
            }
        }
    }
}
