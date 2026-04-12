package com.nitesh.healthmate.network.fcm

import android.util.Log

/**
 * Use case that provides a clean, high-level API for sending FCM notifications
 * to multiple devices.
 *
 * Abstracts the repository layer and performs input sanitisation so that
 * calling code (e.g. a ViewModel) only needs to pass human-readable parameters.
 *
 * @param repository The [FcmRepository] to delegate API calls to.
 */
class FcmUseCase(
    private val repository: FcmRepository = FcmRepository()
) {

    companion object {
        private const val TAG = "FcmUseCase"
    }

    /**
     * Sends a push notification to the given FCM tokens.
     *
     * @param tokens  List of FCM device registration tokens.
     * @param title   Notification title (must not be blank).
     * @param message Notification body text (must not be blank).
     * @param data    Optional custom data payload forwarded to client apps.
     * @return [FcmSendOutcome.Success] on successful delivery,
     *         [FcmSendOutcome.Error] otherwise.
     */
    suspend fun sendNotification(
        tokens: List<String>,
        title: String,
        message: String,
        data: Map<String, String>? = null
    ): FcmSendOutcome {
        // ---- Input validation ----
        if (tokens.isEmpty()) {
            Log.w(TAG, "No tokens provided — skipping send")
            return FcmSendOutcome.Error("No device tokens provided")
        }
        if (title.isBlank()) {
            return FcmSendOutcome.Error("Notification title cannot be empty")
        }
        if (message.isBlank()) {
            return FcmSendOutcome.Error("Notification message cannot be empty")
        }

        // ---- Delegate to repository ----
        return when (val result = repository.sendNotification(tokens, title, message, data)) {
            is FcmRepository.SendResult.Success -> {
                val response = result.response
                Log.d(
                    TAG,
                    "Notification sent — success=${response?.success}, failure=${response?.failure}"
                )
                FcmSendOutcome.Success(
                    successCount = response?.success ?: 0,
                    failureCount = response?.failure ?: 0
                )
            }
            is FcmRepository.SendResult.Failure -> {
                Log.e(TAG, "Notification send failed: ${result.message}")
                FcmSendOutcome.Error(result.message)
            }
        }
    }

    /**
     * Outcome of [sendNotification], consumed by higher-level callers.
     */
    sealed class FcmSendOutcome {
        /**
         * At least one token was accepted by FCM.
         *
         * @param successCount Number of tokens the message was delivered to.
         * @param failureCount Number of tokens that failed.
         */
        data class Success(
            val successCount: Int,
            val failureCount: Int
        ) : FcmSendOutcome()

        /**
         * The entire send operation failed.
         *
         * @param message Human-readable error description.
         */
        data class Error(val message: String) : FcmSendOutcome()
    }
}

