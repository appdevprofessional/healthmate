package com.nitesh.healthmate.app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Helper that fetches the current FCM device token and persists it via [FcmTokenRepository].
 *
 * Designed to be called from a ViewModel or coroutine scope after a successful
 * "hospital" login. All operations are suspend-based and IO-safe.
 */
object FcmTokenHelper {

    private const val TAG = "FcmTokenHelper"

    /**
     * Fetches the FCM token and saves it to Firestore for the given [userId].
     *
     * This is a fire-and-forget-safe call — failures are logged but never propagated
     * as exceptions so they cannot break the login flow.
     *
     * @param userId The hospital user's identifier.
     * @param repository Optional [FcmTokenRepository] instance (default creates a new one).
     */
    suspend fun fetchAndSaveToken(
        userId: String,
        repository: FcmTokenRepository = FcmTokenRepository()
    ) {
        withContext(Dispatchers.IO) {
            try {
                val token = FirebaseMessaging.getInstance().token.await()
                if (token.isNullOrBlank()) {
                    Log.w(TAG, "FCM token is null or blank — skipping Firestore write")
                    return@withContext
                }
                Log.d(TAG, "FCM token fetched: $token")
                repository.saveFcmToken(userId, token)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch FCM token", e)
            }
        }
    }
}

