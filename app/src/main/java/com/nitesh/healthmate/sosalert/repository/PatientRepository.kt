package com.nitesh.healthmate.sosalert.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository that handles Firestore interactions for Patient data.
 *
 * Specifically, it provides a method to update only the emergency contact
 * fields on an existing patient document without overwriting other fields.
 *
 * Collection: `patients`
 * Document ID: the patient's unique [id] (same as the logged-in userId).
 *
 * All Firestore calls run on [Dispatchers.IO].
 */
class PatientRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val COLLECTION_PATIENTS = "patients"

        // Field keys — must match the Firestore document structure
        private const val FIELD_ADRESS = "adress"
        private const val FIELD_EMERGENCY_CONTACT = "emergency_cotanct"
        private const val FIELD_EMERGENCY_VOLUNTEER_NAME = "emergency_volunteerName"
    }

    /**
     * Updates **only** the emergency-contact fields on the patient document.
     *
     * Uses Firestore `update()` so that all other fields in the document
     * (name, mail_id, current_lat, current_lng, etc.) remain untouched.
     *
     * @param patientId       The document ID in the `patients` collection.
     * @param volunteerName   Updated volunteer name.
     * @param contactNumber   Updated emergency contact number.
     * @param address         Updated address.
     * @return [UpdateResult.Success] on success, or [UpdateResult.Failure] with a message.
     */
    suspend fun updateEmergencyContact(
        patientId: String,
        volunteerName: String,
        contactNumber: String,
        address: String
    ): UpdateResult = withContext(Dispatchers.IO) {
        try {
            val updates = mapOf(
                FIELD_EMERGENCY_VOLUNTEER_NAME to volunteerName,
                FIELD_EMERGENCY_CONTACT to contactNumber,
                FIELD_ADRESS to address
            )

            firestore
                .collection(COLLECTION_PATIENTS)
                .document(patientId)
                .update(updates)
                .await()

            UpdateResult.Success
        } catch (e: Exception) {
            UpdateResult.Failure(e.message ?: "Failed to update emergency contact in Firestore")
        }
    }

    /**
     * Result wrapper returned by [updateEmergencyContact].
     */
    sealed class UpdateResult {
        data object Success : UpdateResult()
        data class Failure(val message: String) : UpdateResult()
    }
}

