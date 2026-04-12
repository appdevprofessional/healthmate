package com.nitesh.healthmate.network.fcm.model

import com.google.gson.annotations.SerializedName

/**
 * Response body returned by `POST fcm/send`.
 *
 * @param multicastId Unique ID for the multicast message.
 * @param success     Number of tokens the message was successfully sent to.
 * @param failure     Number of tokens that failed to receive the message.
 * @param results     Per-token result list (may contain `message_id` or `error`).
 */
data class FcmResponse(
    @SerializedName("multicast_id")
    val multicastId: Long? = null,

    @SerializedName("success")
    val success: Int = 0,

    @SerializedName("failure")
    val failure: Int = 0,

    @SerializedName("results")
    val results: List<FcmTokenResult>? = null
)

/**
 * Per-token result inside [FcmResponse.results].
 */
data class FcmTokenResult(
    @SerializedName("message_id")
    val messageId: String? = null,

    @SerializedName("error")
    val error: String? = null
)

