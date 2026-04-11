package com.nitesh.healthmate.login.repository

import com.google.firebase.firestore.FirebaseFirestore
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
 * All Firestore calls run on [Dispatchers.IO] and are exposed as
 * suspend functions so the ViewModel can call them from a coroutine scope.
 */
class LoginRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val COLLECTION_HEALTHMATE = "healthmate"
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
}

