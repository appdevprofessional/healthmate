package com.nitesh.healthmate.login.usecase

import com.nitesh.healthmate.login.repository.LoginRepository
import com.nitesh.healthmate.sosalert.model.Patient

/**
 * Use case encapsulating login business logic.
 *
 * Sits between the ViewModel and Repository layers:
 * 1. Validates user input (non-empty fields, basic format checks).
 * 2. Delegates the Firestore query to [LoginRepository].
 * 3. Maps repository results to use-case–level outcomes.
 *
 * Keeps the ViewModel free of validation details and the Repository
 * free of business rules.
 */
class LoginUseCase(
    private val repository: LoginRepository
) {

    /**
     * Validates inputs then attempts login via Firestore.
     *
     * @param userId   Raw userId from the EditText.
     * @param password Raw password from the EditText.
     * @return [LoginOutcome.Success] with user type, or [LoginOutcome.ValidationError] /
     *         [LoginOutcome.AuthError] with a user-facing message.
     */
    suspend fun execute(userId: String, password: String): LoginOutcome {
        // ---------- Input validation ----------
        if (userId.isBlank()) {
            return LoginOutcome.ValidationError("Please enter your username")
        }
        if (password.isBlank()) {
            return LoginOutcome.ValidationError("Please enter your password")
        }
        if (password.length < 3) {
            return LoginOutcome.ValidationError("Password must be at least 3 characters")
        }

        // ---------- Repository call ----------
        return when (val result = repository.login(userId.trim(), password)) {
            is LoginRepository.LoginResult.Success ->
                LoginOutcome.Success(type = result.type)
            is LoginRepository.LoginResult.Failure ->
                LoginOutcome.AuthError(message = result.message)
        }
    }

    /**
     * Outcome of [execute], consumed by the ViewModel.
     */
    sealed class LoginOutcome {
        data class Success(val type: String) : LoginOutcome()
        data class ValidationError(val message: String) : LoginOutcome()
        data class AuthError(val message: String) : LoginOutcome()
    }

    // -------------------------------------------------------------------------
    // Patient data fetch
    // -------------------------------------------------------------------------

    /**
     * Fetches the patient document from Firestore via the repository and
     * returns the mapped [Patient] model.
     *
     * @param userId The logged-in user's identifier (used as Firestore document ID).
     * @return [PatientDataOutcome.Success] with the [Patient], or [PatientDataOutcome.Error].
     */
    suspend fun fetchPatientData(userId: String): PatientDataOutcome {
        return when (val result = repository.fetchPatient(userId)) {
            is LoginRepository.PatientResult.Success ->
                PatientDataOutcome.Success(result.patient)
            is LoginRepository.PatientResult.Failure ->
                PatientDataOutcome.Error(result.message)
        }
    }

    /**
     * Outcome of [fetchPatientData], consumed by the ViewModel.
     */
    sealed class PatientDataOutcome {
        data class Success(val patient: Patient) : PatientDataOutcome()
        data class Error(val message: String) : PatientDataOutcome()
    }
}

