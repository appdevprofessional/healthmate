package com.nitesh.healthmate.app

// MyFirebaseMessagingService.kt (example in Kotlin)
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Log.d("FCM_TOKEN", "Refreshed token: $token")
        // Send token to your app server.
        // You can also save it in shared preferences for later use.
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("FCM_MESSAGE", "From: ${remoteMessage.from}")

        // Check if message contains a data payload.
        remoteMessage.data.isNotEmpty().let {
            Log.d("FCM_MESSAGE", "Message data payload: " + remoteMessage.data)
            // Handle data payload here. E.g., trigger a local notification.
        }

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d("FCM_MESSAGE", "Message Notification Body: ${it.body}")
            // Handle notification payload here. E.g., display a custom notification.
        }
    }
}
