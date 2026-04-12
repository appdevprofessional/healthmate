package com.nitesh.healthmate.network.fcm

import android.util.Log
import com.nitesh.healthmate.network.fcm.model.FcmNotification
import com.nitesh.healthmate.network.fcm.model.FcmRequest
import com.nitesh.healthmate.network.fcm.model.FcmResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository that encapsulates Retrofit calls to the FCM send API.
 *
 * Handles:
 * - Building the [FcmRequest] from caller-provided parameters.
 * - Executing the API call on [Dispatchers.IO].
 * - Mapping HTTP responses and exceptions to [SendResult].
 *
 * @param apiService The Retrofit [FcmApiService] to use. Defaults to the
 *                   singleton provided by [RetrofitClient].
 */
class FcmRepository(
    private val apiService: FcmApiService = RetrofitClient.fcmApiService
) {

    companion object {
        private const val TAG = "FcmRepository"
    }

    /**
     * Sends a notification to the specified FCM tokens.
     *
     * @param tokens List of FCM device registration tokens (must not be empty).
     * @param title  Notification title.
     * @param body   Notification body.
     * @param data   Optional custom data payload (key-value pairs).
     * @return [SendResult.Success] with the [FcmResponse], or [SendResult.Failure].
     */
    suspend fun sendNotification(
        tokens: List<String>,
        title: String,
        body: String,
        data: Map<String, String>? = null
    ): SendResult = withContext(Dispatchers.IO) {
        // Guard: empty token list
        if (tokens.isEmpty()) {
            Log.w(TAG, "sendNotification called with empty token list — aborting")
            return@withContext SendResult.Failure("No FCM tokens provided")
        }

        // Filter out blank tokens
        val validTokens = tokens.filter { it.isNotBlank() }
        if (validTokens.isEmpty()) {
            Log.w(TAG, "All provided tokens are blank — aborting")
            return@withContext SendResult.Failure("All FCM tokens are blank or invalid")
        }

        val request = FcmRequest(
            registrationIds = validTokens,
            notification = FcmNotification(title = title, body = body),
            data = data
        )

        try {
            val response = apiService.sendNotification(request)

            if (response.isSuccessful) {
                val fcmResponse = response.body()
                Log.d(
                    TAG,
                    "FCM send success — multicastId=${fcmResponse?.multicastId}, " +
                            "success=${fcmResponse?.success}, failure=${fcmResponse?.failure}"
                )
                // Log per-token errors for debugging
                fcmResponse?.results?.forEachIndexed { index, result ->
                    if (result.error != null) {
                        Log.w(TAG, "Token[$index] failed: ${result.error}")
                    }
                }
                SendResult.Success(fcmResponse)
            } else {
                val errorBody = response.errorBody()?.string().orEmpty()
                Log.e(TAG, "FCM send failed — HTTP ${response.code()}: $errorBody")
                SendResult.Failure("HTTP ${response.code()}: $errorBody")
            }
        } catch (e: Exception) {
            Log.e(TAG, "FCM send exception", e)
            SendResult.Failure(e.message ?: "Unknown network error")
        }
    }

    /**
     * Result wrapper for [sendNotification].
     */
    sealed class SendResult {
        data class Success(val response: FcmResponse?) : SendResult()
        data class Failure(val message: String) : SendResult()
    }
}

