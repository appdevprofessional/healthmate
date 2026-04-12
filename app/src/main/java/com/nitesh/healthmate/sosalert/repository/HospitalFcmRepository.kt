package com.nitesh.healthmate.sosalert.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository that fetches all hospital FCM device tokens from Firestore.
 *
 * Firestore structure:
 * ```
 * Collection : hospitals
 * Document   : <hospitalId>
 * Field      : fcm_id → <token>
 * ```
 *
 * All Firestore calls run on [Dispatchers.IO].
 */
class HospitalFcmRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val TAG = "HospitalFcmRepo"
        private const val COLLECTION_HOSPITALS = "hospitals"
        private const val FIELD_FCM_ID = "fcm_id"
    }

    /**
     * Fetches every document in the `hospitals` collection and extracts the
     * `fcm_id` field from each.
     *
     * Null, blank, or missing `fcm_id` values are silently ignored.
     *
     * @return [FetchResult.Success] with the list of valid FCM tokens, or
     *         [FetchResult.Failure] with an error message.
     */
    suspend fun fetchAllHospitalFcmIds(): FetchResult = withContext(Dispatchers.IO) {
        try {
            val querySnapshot = firestore
                .collection(COLLECTION_HOSPITALS)
                .get()
                .await()

            val fcmIds = querySnapshot.documents.mapNotNull { document ->
                val fcmId = document.getString(FIELD_FCM_ID)?.trim()
                if (fcmId.isNullOrEmpty()) {
                    Log.w(TAG, "Skipping document ${document.id} — fcm_id is null or empty")
                    null
                } else {
                    fcmId
                }
            }.filter { it.isNotEmpty() }

            Log.d(TAG, "Fetched ${fcmIds.size} hospital FCM IDs from ${querySnapshot.size()} documents")
            FetchResult.Success(fcmIds)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch hospital FCM IDs", e)
            FetchResult.Failure(e.message ?: "Failed to fetch hospital FCM IDs")
        }
    }

    /**
     * Result wrapper returned by [fetchAllHospitalFcmIds].
     */
    sealed class FetchResult {
        data class Success(val fcmIds: List<String>) : FetchResult()
        data class Failure(val message: String) : FetchResult()
    }
}

