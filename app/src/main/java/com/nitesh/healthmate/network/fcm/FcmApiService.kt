package com.nitesh.healthmate.network.fcm

import com.nitesh.healthmate.network.fcm.model.FcmRequest
import com.nitesh.healthmate.network.fcm.model.FcmResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit API interface for the FCM legacy HTTP API.
 *
 * Endpoint: `POST https://fcm.googleapis.com/fcm/send`
 *
 * Authorization header is injected via an OkHttp interceptor in [RetrofitClient].
 */
interface FcmApiService {

    /**
     * Sends a push notification to one or more devices.
     *
     * @param request The [FcmRequest] containing recipient tokens, notification, and data.
     * @return A Retrofit [Response] wrapping the FCM [FcmResponse].
     */
    @POST("fcm/send")
    suspend fun sendNotification(
        @Body request: FcmRequest
    ): Response<FcmResponse>
}

