package com.nitesh.healthmate.login.model

/**
 * Represents the UI state of the Login screen.
 *
 * The ViewModel emits one of these sealed variants;
 * the Activity observes and renders accordingly.
 *
 * States:
 * - [Idle]    → Initial state, no operation in progress.
 * - [Loading] → Login request is in progress (disable UI, show loader).
 * - [Success] → Firestore matched; carries the user [type] for navigation routing.
 * - [Error]   → Login failed; carries a human-readable [message].
 */
sealed class LoginUiState {
    data object Idle : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val type: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

