package com.nitesh.healthmate.network.fcm.model

/**
 * Represents the `data` block in the FCM payload.
 *
 * Uses a flexible key-value map so callers can pass any custom data
 * they need without changing this model.
 *
 * @param payload Arbitrary key-value pairs delivered as the `data` payload.
 */
data class FcmData(
    val payload: Map<String, String> = emptyMap()
)

