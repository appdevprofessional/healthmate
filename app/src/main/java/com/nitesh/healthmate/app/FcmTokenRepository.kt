package com.nitesh.healthmate.app

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository responsible for persisting the FCM token in Firestore.
 *
 * Firestore structure:
 * ```
 * Collection : hospitals
 * Document   : <userId>
 * Field      : fcm_id → <token>
 * ```
 *
 * Uses [SetOptions.merge] so that existing fields in the document are not overwritten.
 */
class FcmTokenRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val TAG = "FcmTokenRepository"
        private const val COLLECTION_HOSPITALS = "hospitals"
        private const val FIELD_FCM_ID = "fcm_id"
    }

    /**
     * Saves or updates the FCM token for the given [userId].
     *
     * - If the document exists → merges the `fcm_id` field.
     * - If it does not exist → creates the document with the `fcm_id` field.
     *
     * @param userId The hospital user's identifier (used as document ID).
     * @param token  The FCM device token.
     * @return `true` on success, `false` on failure.
     */
    suspend fun saveFcmToken(userId: String, token: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val data = mapOf(FIELD_FCM_ID to token)
                firestore.collection(COLLECTION_HOSPITALS)
                    .document(userId)
                    .set(data, SetOptions.merge())
                    .await()
                Log.d(TAG, "FCM token saved for userId=$userId")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save FCM token for userId=$userId", e)
                false
            }
        }
}

