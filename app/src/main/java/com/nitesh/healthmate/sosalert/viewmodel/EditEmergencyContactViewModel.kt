package com.nitesh.healthmate.sosalert.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nitesh.healthmate.common.DataStore
import com.nitesh.healthmate.sosalert.model.EditEmergencyContactUiState
import com.nitesh.healthmate.sosalert.model.Patient
import com.nitesh.healthmate.sosalert.repository.PatientRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the Edit Emergency Contact screen.
 *
 * Responsibilities:
 * - Loads the current Patient from [DataStore] and pre-populates the UI state
 * - Validates all three input fields on save
 * - Merges the edited fields back into the existing Patient and persists via [DataStore]
 * - Syncs the updated fields to Firebase Firestore via [PatientRepository]
 *
 * Only the following Patient fields are updated on save:
 *   - adress
 *   - emergency_cotanct
 *   - emergency_volunteerName
 *
 * All other Patient fields (id, name, current_lat, current_lng, mail_id) remain unchanged.
 */
class EditEmergencyContactViewModel(
    application: Application,
    private val patientRepository: PatientRepository
) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "EditEmergencyVM"
        private const val MIN_PHONE_DIGITS = 7
        private const val MAX_PHONE_DIGITS = 15
    }

    private val _uiState = MutableLiveData(EditEmergencyContactUiState())
    /** Single source of truth for the Edit Emergency Contact screen. */
    val uiState: LiveData<EditEmergencyContactUiState> get() = _uiState

    /**
     * Loads the saved Patient from [DataStore] and populates the UI state.
     * Must be called by the Fragment **after** the observer is attached, so the
     * emission is guaranteed to reach a live observer.
     */
    fun loadPatientData() {
        val existing = DataStore.getPatient(getApplication()) ?: return
        _uiState.value = EditEmergencyContactUiState(
            volunteerName = existing.emergency_volunteerName.orEmpty(),
            contactNumber = existing.emergency_cotanct.orEmpty(),
            address       = existing.adress.orEmpty()
        )
    }

    /**
     * Validates inputs, saves locally, then syncs to Firestore.
     *
     * Flow:
     * 1. Validate all three fields — emit errors and return if invalid.
     * 2. Merge the 3 editable fields into the existing Patient (other fields unchanged).
     * 3. Persist locally via [DataStore.savePatient] — this always succeeds first.
     * 4. Launch a coroutine to push the same 3 fields to Firestore via [PatientRepository].
     *    - On Firestore success → emit saved = true.
     *    - On Firestore failure → emit saved = true (local save succeeded) +
     *      syncError with a user-facing message; log the error.
     *
     * The UI is never blocked by the Firestore call.
     */
    fun onSaveClicked(name: String, contact: String, address: String) {
        // ---- Validation ----
        val nameError    = validateName(name)
        val contactError = validateContact(contact)
        val addressError = validateAddress(address)

        if (nameError != null || contactError != null || addressError != null) {
            _uiState.value = EditEmergencyContactUiState(
                volunteerName      = name,
                contactNumber      = contact,
                address            = address,
                volunteerNameError = nameError,
                contactNumberError = contactError,
                addressError       = addressError,
                saved              = false
            )
            return
        }

        // ---- Local save ----
        val ctx      = getApplication<Application>()
        val existing = DataStore.getPatient(ctx)
        val updated: Patient = if (existing != null) {
            existing.copy(
                adress                  = address,
                emergency_cotanct       = contact,
                emergency_volunteerName = name
            )
        } else {
            // Should not happen in normal flow (patient saved at login),
            // but handle defensively.
            Log.w(TAG, "No existing Patient in DataStore — creating stub.")
            Patient(
                id                      = "",
                adress                  = address,
                emergency_cotanct       = contact,
                emergency_volunteerName = name
            )
        }
        DataStore.savePatient(ctx, updated)

        // ---- Firestore sync (non-blocking) ----
        if (updated.id.isNotBlank()) {
            viewModelScope.launch {
                val result = patientRepository.updateEmergencyContact(
                    patientId     = updated.id,
                    volunteerName = name,
                    contactNumber = contact,
                    address       = address
                )
                when (result) {
                    is PatientRepository.UpdateResult.Success -> {
                        Log.d(TAG, "Firestore sync succeeded for patient=${updated.id}")
                        _uiState.value = EditEmergencyContactUiState(
                            volunteerName = name,
                            contactNumber = contact,
                            address       = address,
                            saved         = true
                        )
                    }
                    is PatientRepository.UpdateResult.Failure -> {
                        Log.e(TAG, "Firestore sync failed: ${result.message}")
                        // Local save already succeeded — still mark as saved,
                        // but carry a non-fatal sync error for the UI.
                        _uiState.value = EditEmergencyContactUiState(
                            volunteerName = name,
                            contactNumber = contact,
                            address       = address,
                            saved         = true,
                            syncError     = "Saved locally. Cloud sync failed — will retry later."
                        )
                    }
                }
            }
        } else {
            Log.w(TAG, "Patient ID is blank — skipping Firestore sync.")
            _uiState.value = EditEmergencyContactUiState(
                volunteerName = name,
                contactNumber = contact,
                address       = address,
                saved         = true,
                syncError     = "Saved locally. Cloud sync skipped — patient ID unavailable."
            )
        }
    }

    /**
     * Must be called after the Fragment has consumed the saved / syncError
     * events to prevent re-delivery on re-subscription.
     */
    fun onSaveEventConsumed() {
        _uiState.value = _uiState.value?.copy(saved = false, syncError = null)
    }

    // -------------------------------------------------------------------------
    // Validators
    // -------------------------------------------------------------------------

    private fun validateName(name: String): String? =
        if (name.isBlank()) "Volunteer name cannot be empty" else null

    private fun validateContact(contact: String): String? {
        val digits = contact.filter { it.isDigit() }
        return when {
            contact.isBlank() -> "Contact number cannot be empty"
            digits.length < MIN_PHONE_DIGITS -> "Enter a valid phone number (min $MIN_PHONE_DIGITS digits)"
            digits.length > MAX_PHONE_DIGITS -> "Phone number is too long (max $MAX_PHONE_DIGITS digits)"
            else -> null
        }
    }

    private fun validateAddress(address: String): String? =
        if (address.isBlank()) "Address cannot be empty" else null
}
