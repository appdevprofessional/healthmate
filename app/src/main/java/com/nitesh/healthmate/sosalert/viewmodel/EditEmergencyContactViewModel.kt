package com.nitesh.healthmate.sosalert.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.sosalert.model.EditEmergencyContactUiState

/**
 * ViewModel for the Edit Emergency Contact screen.
 *
 * Responsibilities:
 * - Holds and exposes [EditEmergencyContactUiState] for the Fragment to observe
 * - Validates all three input fields on save
 *
 * Does NOT reference Views, Fragments, or persist any data.
 * Persistence can be added later by injecting a UseCase/Repository.
 */
class EditEmergencyContactViewModel : ViewModel() {

    private val _uiState = MutableLiveData(EditEmergencyContactUiState())
    /** Single source of truth for the Edit Emergency Contact screen. */
    val uiState: LiveData<EditEmergencyContactUiState> get() = _uiState

    companion object {
        private const val MIN_PHONE_DIGITS = 7
        private const val MAX_PHONE_DIGITS = 15
    }

    /**
     * Validates inputs and either emits field errors or a [EditEmergencyContactUiState.saved]=true
     * success event.
     *
     * Validation rules:
     * - Volunteer name  : must not be blank
     * - Contact number  : must contain 7–15 digits (leading '+', spaces, dashes ignored)
     * - Address         : must not be blank
     *
     * TODO: inject a UseCase and call it here once persistence is required.
     */
    fun onSaveClicked(name: String, contact: String, address: String) {
        val nameError = validateName(name)
        val contactError = validateContact(contact)
        val addressError = validateAddress(address)

        _uiState.value = if (nameError != null || contactError != null || addressError != null) {
            EditEmergencyContactUiState(
                volunteerName = name,
                contactNumber = contact,
                address = address,
                volunteerNameError = nameError,
                contactNumberError = contactError,
                addressError = addressError,
                saved = false
            )
        } else {
            // TODO: call useCase.saveContact(name, contact, address) here
            EditEmergencyContactUiState(
                volunteerName = name,
                contactNumber = contact,
                address = address,
                saved = true
            )
        }
    }

    /**
     * Must be called after the Fragment has consumed the [EditEmergencyContactUiState.saved]
     * event to prevent it being re-delivered on re-subscription.
     */
    fun onSaveEventConsumed() {
        _uiState.value = _uiState.value?.copy(saved = false)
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
