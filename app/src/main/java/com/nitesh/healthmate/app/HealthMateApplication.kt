package com.nitesh.healthmate.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.ProcessLifecycleOwner

/**
 * Custom [Application] class for HealthMate.
 *
 * Responsibilities:
 * - Creates the FCM notification channel early so it is available when the system
 *   handles background / killed notifications automatically.
 * - Registers [AppLifecycleObserver] to track app foreground / background state.
 * - Registers Activity lifecycle callbacks so [AppLifecycleObserver] can hold
 *   a reference to the current foreground Activity (used for in-app dialogs).
 * - Serves as the single entry-point for global initialisation.
 */
class HealthMateApplication : Application() {

    companion object {
        /** Must match the value in `@string/default_notification_channel_id` and the Service. */
        const val NOTIFICATION_CHANNEL_ID = "healthmate_notifications"
        private const val NOTIFICATION_CHANNEL_NAME = "HealthMate Notifications"

        /**
         * Creates the default notification channel (Android 8+).
         * Safe to call multiple times — the system ignores duplicate creation.
         */
        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    NOTIFICATION_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications from HealthMate"
                }
                val manager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(channel)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        // Create the notification channel EARLY so it exists for background / killed FCM messages
        createNotificationChannel(this)

        // Register lifecycle observer so we can detect foreground / background
        ProcessLifecycleOwner.get().lifecycle.addObserver(AppLifecycleObserver)
        // Register activity callbacks so we can track the current foreground Activity
        registerActivityLifecycleCallbacks(AppLifecycleObserver)
    }
}


