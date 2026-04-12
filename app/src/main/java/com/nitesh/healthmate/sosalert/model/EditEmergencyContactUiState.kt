package com.nitesh.healthmate.sosalert.model

/**
 * Represents the full UI state for the Edit Emergency Contact screen.
 *
 * All validation error fields are nullable strings:
 * - `null`  → field is valid / not yet validated
 * - non-null → error message to display under the input field
 *
 * [saved] flips to `true` once the user taps Save with valid inputs,
 * so the Fragment can show the success feedback and/or navigate back.
 *
 * [syncError] is non-null when the local save succeeded but the Firestore
 * sync failed — the Fragment can show a non-blocking Snackbar/Toast.
 */
data class EditEmergencyContactUiState(
    val volunteerName: String = "",
    val contactNumber: String = "",
    val address: String = "",

    val volunteerNameError: String? = null,
    val contactNumberError: String? = null,
    val addressError: String? = null,

    /** True after a successful save action — reset to false after the event is consumed. */
    val saved: Boolean = false,

    /** Non-null when local save succeeded but Firestore sync failed. */
    val syncError: String? = null
)

