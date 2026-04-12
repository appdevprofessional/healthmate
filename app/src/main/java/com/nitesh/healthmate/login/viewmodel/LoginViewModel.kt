package com.nitesh.healthmate.login.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nitesh.healthmate.app.FcmTokenHelper
import com.nitesh.healthmate.common.DataStore
import com.nitesh.healthmate.login.model.LoginUiState
import com.nitesh.healthmate.login.usecase.LoginUseCase
import com.nitesh.healthmate.sosalert.repository.HospitalFcmRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the Login screen.
 *
 * Responsibilities:
 * - Orchestrates the login flow by calling [LoginUseCase].
 * - Exposes an immutable [LiveData]<[LoginUiState]> for the Activity to observe.
 * - Maps use-case outcomes to UI states (Loading / Success / Error).
 * - Triggers FCM token persistence for hospital-type users.
 *
 * Does NOT:
 * - Hold Android Context references.
 * - Contain navigation logic (Activity decides based on [LoginUiState.Success.type]).
 * - Contain input validation rules (delegated to UseCase).
 */
class LoginViewModel(
    private val useCase: LoginUseCase,
    private val hospitalFcmRepository: HospitalFcmRepository = HospitalFcmRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "LoginViewModel"
    }

    private val _loginState = MutableLiveData<LoginUiState>(LoginUiState.Idle)

    /**
     * Observable login UI state.
     *
     * Possible emissions:
     * - [LoginUiState.Idle]    → default, nothing happening
     * - [LoginUiState.Loading] → Firestore query in-flight
     * - [LoginUiState.Success] → credentials valid; [LoginUiState.Success.type] carries routing info
     * - [LoginUiState.Error]   → validation or auth failure with a message
     */
    val loginState: LiveData<LoginUiState> get() = _loginState

    /**
     * Initiates the login flow.
     *
     * Called by the Activity on login button click.
     * Input validation → Firestore query → state emission.
     *
     * @param userId   Raw text from the userId EditText.
     * @param password Raw text from the password EditText.
     */
    fun login(userId: String, password: String) {
        _loginState.value = LoginUiState.Loading

        viewModelScope.launch {
            val outcome = useCase.execute(userId, password)

            _loginState.value = when (outcome) {
                is LoginUseCase.LoginOutcome.Success ->
                    LoginUiState.Success(type = outcome.type)

                is LoginUseCase.LoginOutcome.ValidationError ->
                    LoginUiState.Error(message = outcome.message)

                is LoginUseCase.LoginOutcome.AuthError ->
                    LoginUiState.Error(message = outcome.message)
            }
        }
    }

    /**
     * Fetches the FCM device token and persists it in Firestore for hospital users.
     *
     * This is a fire-and-forget operation — it runs in [viewModelScope] and
     * does not block the login navigation flow. Errors are logged but never
     * propagated to the UI.
     *
     * @param userId The hospital user's identifier (used as Firestore document ID).
     */
    fun saveFcmTokenForHospital(userId: String) {
        viewModelScope.launch {
            try {
                FcmTokenHelper.fetchAndSaveToken(userId)
            } catch (e: Exception) {
                Log.e(TAG, "FCM token save failed for hospital userId=$userId", e)
            }
        }
    }

    /**
     * Fetches the patient document from Firestore and persists it locally
     * via [DataStore.savePatient].
     *
     * This is a fire-and-forget operation — it runs in [viewModelScope] and
     * does not block the login navigation flow. Errors are logged but never
     * propagated to the UI.
     *
     * @param context Application context used by [DataStore].
     * @param userId  The patient's identifier (used as Firestore document ID).
     */
    fun fetchAndSavePatient(context: Context, userId: String) {
        viewModelScope.launch {
            try {
                when (val outcome = useCase.fetchPatientData(userId)) {
                    is LoginUseCase.PatientDataOutcome.Success -> {
                        DataStore.savePatient(context, outcome.patient)
                        Log.d(TAG, "Patient data saved for userId=$userId")
                    }
                    is LoginUseCase.PatientDataOutcome.Error -> {
                        Log.e(TAG, "Patient fetch failed: ${outcome.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Patient fetch/save failed for userId=$userId", e)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Hospital FCM list
    // -------------------------------------------------------------------------

    /**
     * Fetches all hospital FCM tokens from Firestore and persists them
     * locally via [DataStore.saveHospitalFcmList].
     *
     * This is a fire-and-forget operation — it runs in [viewModelScope] and
     * does not block any UI flow. Errors are logged but never propagated
     * to the UI.
     *
     * Called for **all** user types at login so that [DataStore.getHospitalFcmList]
     * is available regardless of whether the user is a patient or a hospital.
     *
     * @param context Application context used by [DataStore].
     */
    fun fetchAndSaveHospitalFcmIds(context: Context) {
        viewModelScope.launch {
            try {
                when (val result = hospitalFcmRepository.fetchAllHospitalFcmIds()) {
                    is HospitalFcmRepository.FetchResult.Success -> {
                        DataStore.saveHospitalFcmList(context, result.fcmIds)
                        Log.d(TAG, "Saved ${result.fcmIds.size} hospital FCM IDs to DataStore")
                    }
                    is HospitalFcmRepository.FetchResult.Failure -> {
                        Log.e(TAG, "Hospital FCM fetch failed: ${result.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Hospital FCM fetch/save failed", e)
            }
        }
    }

    /**
     * Resets login state back to [LoginUiState.Idle].
     * Call after the Activity has consumed a Success/Error event to avoid re-triggering.
     */
    fun resetState() {
        _loginState.value = LoginUiState.Idle
    }
}
