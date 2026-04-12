package com.nitesh.healthmate.login.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.nitesh.healthmate.sosalert.model.Patient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository that handles all Firestore interactions for the Login feature.
 *
 * Uses the `healthmate` collection where each document contains:
 * - `userId`   — unique user identifier
 * - `password` — user password
 * - `type`     — user role ("hospital" or "customer")
 *
 * Also fetches patient details from the `patients` collection
 * when the logged-in user is of type "customer".
 *
 * All Firestore calls run on [Dispatchers.IO] and are exposed as
 * suspend functions so the ViewModel can call them from a coroutine scope.
 */
class LoginRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val COLLECTION_HEALTHMATE = "healthmate"
        private const val COLLECTION_PATIENTS = "patients"
        private const val FIELD_USER_ID = "userId"
        private const val FIELD_PASSWORD = "password"
        private const val FIELD_TYPE = "type"
    }

    /**
     * Queries Firestore for a document whose [FIELD_USER_ID] matches [userId],
     * validates the [password], and returns the user type on success.
     *
     * @param userId   The userId entered by the user.
     * @param password The password entered by the user.
     * @return [LoginResult.Success] with the user type, or [LoginResult.Failure] with an error message.
     */
    suspend fun login(userId: String, password: String): LoginResult =
        withContext(Dispatchers.IO) {
            try {
                val querySnapshot = firestore.collection(COLLECTION_HEALTHMATE)
                    .whereEqualTo(FIELD_USER_ID, userId)
                    .get()
                    .await()

                if (querySnapshot.isEmpty) {
                    return@withContext LoginResult.Failure("User not found")
                }

                val document = querySnapshot.documents.first()
                val storedPassword = document.getString(FIELD_PASSWORD)
                val userType = document.getString(FIELD_TYPE)

                when {
                    storedPassword != password ->
                        LoginResult.Failure("Wrong password")
                    userType.isNullOrBlank() ->
                        LoginResult.Failure("User type not configured. Contact support.")
                    else ->
                        LoginResult.Success(type = userType)
                }
            } catch (e: Exception) {
                LoginResult.Failure(e.message ?: "Network error. Please try again.")
            }
        }

    /**
     * Result wrapper returned by [login].
     */
    sealed class LoginResult {
        data class Success(val type: String) : LoginResult()
        data class Failure(val message: String) : LoginResult()
    }

    // -------------------------------------------------------------------------
    // Patient fetch
    // -------------------------------------------------------------------------

    /**
     * Fetches the patient document from Firestore `patients/{userId}` and maps
     * it to a [Patient] model.
     *
     * Field mapping (Firestore field → Patient property):
     * - document ID          → [Patient.id]
     * - `name`               → [Patient.name]
     * - `adress`             → [Patient.adress]
     * - `current_lat`        → [Patient.current_lat]
     * - `current_lng`        → [Patient.current_lng]
     * - `emergency_cotanct`  → [Patient.emergency_cotanct]
     * - `emergency_volunteerName` → [Patient.emergency_volunteerName]
     *
     * @param userId The logged-in user's identifier (used as the Firestore document ID).
     * @return [PatientResult.Success] with the mapped [Patient], or [PatientResult.Failure].
     */
    suspend fun fetchPatient(userId: String): PatientResult =
        withContext(Dispatchers.IO) {
            try {
                val documentSnapshot = firestore
                    .collection(COLLECTION_PATIENTS)
                    .document(userId)
                    .get()
                    .await()

                if (!documentSnapshot.exists()) {
                    return@withContext PatientResult.Failure("Patient document not found for userId=$userId")
                }

                val patient = Patient(
                    id                      = documentSnapshot.id,
                    name                    = documentSnapshot.getString("name"),
                    adress                  = documentSnapshot.getString("adress"),
                    current_lat             = documentSnapshot.getDouble("current_lat"),
                    current_lng             = documentSnapshot.getDouble("current_lng"),
                    emergency_cotanct       = documentSnapshot.getString("emergency_cotanct"),
                    emergency_volunteerName = documentSnapshot.getString("emergency_volunteerName")
                )

                PatientResult.Success(patient)
            } catch (e: Exception) {
                PatientResult.Failure(e.message ?: "Failed to fetch patient data")
            }
        }

    /**
     * Result wrapper returned by [fetchPatient].
     */
    sealed class PatientResult {
        data class Success(val patient: Patient) : PatientResult()
        data class Failure(val message: String) : PatientResult()
    }
}

