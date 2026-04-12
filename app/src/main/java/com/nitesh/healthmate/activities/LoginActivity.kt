package com.nitesh.healthmate.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.nitesh.healthmate.R
import com.nitesh.healthmate.base.BaseHealthmateActivity
import com.nitesh.healthmate.common.DataStore
import com.nitesh.healthmate.common.SessionManager
import com.nitesh.healthmate.databinding.LoginActivityBinding
import com.nitesh.healthmate.login.model.LoginUiState
import com.nitesh.healthmate.login.repository.LoginRepository
import com.nitesh.healthmate.login.usecase.LoginUseCase
import com.nitesh.healthmate.login.viewmodel.LoginViewModel
import com.nitesh.healthmate.login.viewmodel.LoginViewModelFactory
import com.nitesh.healthmate.sosalert.repository.HospitalFcmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Login screen — thin UI layer following MVVM architecture.
 *
 * Responsibilities:
 * - Captures user input (userId, password)
 * - Delegates login action to [LoginViewModel]
 * - Observes [LoginUiState] and renders Loading / Success / Error states
 * - Handles navigation based on user type returned in [LoginUiState.Success]
 *
 * All business logic (validation, Firestore query) lives in UseCase / Repository layers.
 */
class LoginActivity : BaseHealthmateActivity(), OnClickListener {

    private lateinit var binding: LoginActivityBinding
    private lateinit var viewModel: LoginViewModel
    private var loadingDialog: AlertDialog? = null

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_activity)
        binding = LoginActivityBinding.inflate(layoutInflater)

        // Auto-redirect if user is already logged in
        val session = SessionManager.getInstance(this)
        if (session.isLoggedIn()) {
            val userType = session.getUserType() ?: ""
            // Refresh hospital FCM list in background (ViewModel not initialised yet)
            refreshHospitalFcmListStandalone()
            navigateByUserType(userType)
            return
        }

        setupViewModel()
        setupClickListeners()
        observeLoginState()
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    /**
     * Wires up the ViewModel with its UseCase and Repository dependencies.
     * Follows the same manual-DI pattern used in the sosalert module.
     */
    private fun setupViewModel() {
        val repository = LoginRepository()
        val useCase = LoginUseCase(repository)
        val factory = LoginViewModelFactory(useCase)
        viewModel = ViewModelProvider(this, factory)[LoginViewModel::class.java]
    }

    /**
     * Sets click listeners for interactive views.
     */
    private fun setupClickListeners() {
        findViewById<View>(R.id.login_btn).setOnClickListener {
            onLoginButtonClicked()
        }
        binding.signUpLink.setOnClickListener(this)
    }

    // -------------------------------------------------------------------------
    // User Actions
    // -------------------------------------------------------------------------

    /**
     * Reads input fields and delegates login to the ViewModel.
     */
    private fun onLoginButtonClicked() {
        val userId = findViewById<android.widget.EditText>(R.id.user_name_ed).text.toString()
        val password = findViewById<android.widget.EditText>(R.id.password_ed).text.toString()
        viewModel.login(userId, password)
    }

    // -------------------------------------------------------------------------
    // State Observation
    // -------------------------------------------------------------------------

    /**
     * Observes [LoginViewModel.loginState] and routes to the appropriate UI handler.
     */
    private fun observeLoginState() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginUiState.Idle -> {
                    dismissLoadingDialog()
                    setLoginButtonEnabled(true)
                }

                is LoginUiState.Loading -> {
                    setLoginButtonEnabled(false)
                    showLoadingDialog("Logging in...")
                }

                is LoginUiState.Success -> {
                    dismissLoadingDialog()
                    navigateByUserType(state.type)
                    viewModel.resetState()
                }

                is LoginUiState.Error -> {
                    dismissLoadingDialog()
                    setLoginButtonEnabled(true)
                    showErrorMessage(state.message)
                    viewModel.resetState()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    /**
     * Routes the user to the appropriate landing screen based on Firestore `type` field.
     * Saves the user session before navigating so the login persists across app restarts.
     * For hospital users, triggers FCM token generation and Firestore persistence
     * in parallel (fire-and-forget) so navigation is not blocked.
     * Reuses the exact navigation blocks that already existed in the original code.
     */
    private fun navigateByUserType(type: String) {
        // Persist session
        val userId = findViewById<android.widget.EditText>(R.id.user_name_ed).text.toString().trim()
        SessionManager.getInstance(this).saveSession(userId, type)

        // Fetch and cache hospital FCM IDs for all user types (fire-and-forget)
        if (::viewModel.isInitialized) {
            viewModel.fetchAndSaveHospitalFcmIds(applicationContext)
        } else {
            refreshHospitalFcmListStandalone()
        }

        // For hospital users: trigger FCM token save (fire-and-forget, non-blocking)
        if (type.lowercase() == "hospital" && userId.isNotBlank()) {
            if (::viewModel.isInitialized) {
                viewModel.saveFcmTokenForHospital(userId)
            } else {
                // Auto-redirect path — ViewModel not initialised, use a standalone coroutine
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        com.nitesh.healthmate.app.FcmTokenHelper.fetchAndSaveToken(userId)
                    } catch (e: Exception) {
                        android.util.Log.e("LoginActivity", "FCM token save failed", e)
                    }
                }
            }
        }

        when (type.lowercase()) {
            "hospital" -> {
                startActivity(Intent(this, HospitalLandingActivity::class.java))
                finish()
            }

            "patient" -> {
                // Fetch patient data from Firestore and save to DataStore (fire-and-forget)
                if (::viewModel.isInitialized && userId.isNotBlank()) {
                    viewModel.fetchAndSavePatient(applicationContext, userId)
                }
                startLoginProcess()
            }

            else -> {
                showErrorMessage("Unknown user type: $type")
            }
        }
    }

    /**
     * Preserved from the original implementation.
     * Shows a brief loading dialog then navigates to [LandingActivity].
     */
    private fun startLoginProcess() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_loading, null)
        view.findViewById<TextView>(R.id.progress_dialog_title).text = "Login progress..."
        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()

        dialog.show()

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000) // simulate transition delay
            dialog.dismiss()
            startActivity(Intent(this@LoginActivity, LandingActivity::class.java))
            finish()
        }
    }

    // -------------------------------------------------------------------------
    // UI Helpers
    // -------------------------------------------------------------------------

    /**
     * Shows a non-cancellable loading dialog with the given [message].
     */
    private fun showLoadingDialog(message: String) {
        if (loadingDialog?.isShowing == true) return
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_loading, null)
        view.findViewById<TextView>(R.id.progress_dialog_title).text = message
        loadingDialog = AlertDialog.Builder(this)
            .setView(view)
            .setCancelable(false)
            .create()
        loadingDialog?.show()
    }

    /**
     * Safely dismisses the loading dialog if it is showing.
     */
    private fun dismissLoadingDialog() {
        loadingDialog?.takeIf { it.isShowing }?.dismiss()
        loadingDialog = null
    }

    /**
     * Enables or disables the login button to prevent duplicate submissions.
     */
    private fun setLoginButtonEnabled(enabled: Boolean) {
        findViewById<View>(R.id.login_btn).isEnabled = enabled
    }

    /**
     * Displays an error message to the user via Toast.
     */
    private fun showErrorMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // -------------------------------------------------------------------------
    // Standalone Hospital FCM refresh (no ViewModel required)
    // -------------------------------------------------------------------------

    /**
     * Fetches hospital FCM tokens and saves them to [DataStore] using a standalone
     * coroutine. Used when the ViewModel is not yet initialised (e.g. auto-redirect
     * path where the user is already logged in).
     */
    private fun refreshHospitalFcmListStandalone() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = HospitalFcmRepository()
                when (val result = repo.fetchAllHospitalFcmIds()) {
                    is HospitalFcmRepository.FetchResult.Success -> {
                        DataStore.saveHospitalFcmList(applicationContext, result.fcmIds)
                        Log.d("LoginActivity", "Standalone: saved ${result.fcmIds.size} hospital FCM IDs")
                    }
                    is HospitalFcmRepository.FetchResult.Failure -> {
                        Log.e("LoginActivity", "Standalone: hospital FCM fetch failed: ${result.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "Standalone: hospital FCM fetch/save failed", e)
            }
        }
    }

    // -------------------------------------------------------------------------
    // OnClickListener (sign-up link and other secondary actions)
    // -------------------------------------------------------------------------

    override fun onClick(view: View?) {
        when (view?.id) {
            else -> {
                Log.d("app_log", "Sign-up link clicked")
            }
        }
    }
}
