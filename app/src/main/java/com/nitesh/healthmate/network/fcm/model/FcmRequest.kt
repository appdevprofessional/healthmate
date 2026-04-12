package com.nitesh.healthmate.network.fcm.model

import com.google.gson.annotations.SerializedName

/**
 * The complete request body sent to `POST fcm/send`.
 *
 * Uses `registration_ids` to support multi-device delivery.
 *
 * @param registrationIds List of FCM device tokens to send to.
 * @param notification    The visible notification payload (title + body).
 * @param data            Optional custom data payload forwarded to the client app.
 */
data class FcmRequest(
    @SerializedName("registration_ids")
    val registrationIds: List<String>,

    @SerializedName("notification")
    val notification: FcmNotification,

    @SerializedName("data")
    val data: Map<String, String>? = null
)

