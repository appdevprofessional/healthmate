package com.nitesh.healthmate.network.fcm.model

/**
 * Represents the `notification` block in the FCM payload.
 *
 * @param title The notification title shown on the device.
 * @param body  The notification body text shown on the device.
 */
data class FcmNotification(
    val title: String,
    val body: String
)

