package com.nitesh.healthmate.activities

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.compose.material3.Text
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nitesh.healthmate.R
import com.nitesh.healthmate.base.BaseHealthmateActivity
import com.nitesh.healthmate.common.SessionManager
import com.nitesh.healthmate.databinding.ActivityLandingBinding
import androidx.navigation.ui.setupWithNavController

class LandingActivity : BaseHealthmateActivity() {
    lateinit var binding: ActivityLandingBinding
    lateinit var titleView: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landing)
        enableEdgeToEdge()
        binding = ActivityLandingBinding.inflate(layoutInflater)
        val navView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        titleView = findViewById<TextView?>(R.id.title)
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        val navController = navHostFragment.navController
        // Connect BottomNavigationView with NavController
        navView.setupWithNavController(navController)
        setupActionBar()
        hideActionBar()
        setupLogout()

    }

    // -------------------------------------------------------------------------
    // Logout
    // -------------------------------------------------------------------------

    /**
     * Sets up the logout click listener on the toolbar's logout view.
     */
    private fun setupLogout() {
        findViewById<android.view.View>(R.id.logout_anim_ll)?.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    /**
     * Shows a confirmation dialog before logging out.
     */
    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                performLogout()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    /**
     * Clears session and navigates to [LoginActivity] with a cleared back stack.
     */
    private fun performLogout() {
        SessionManager.getInstance(this).clearSession(this)
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun setupActionBar() {
        supportActionBar?.apply {
            setDisplayShowCustomEnabled(true)  // Enable custom view
            setDisplayShowTitleEnabled(false) // Hide default title
            customView = LayoutInflater.from(this@LandingActivity)
                .inflate(R.layout.action_bar, null)
        }

        setTitle("New Title")
        showBackButton()
    }

    override fun setTitle(title: CharSequence?) {
        titleView.setText(title)
    }


    fun showActionBar() = supportActionBar?.show()
    fun hideActionBar() = supportActionBar?.hide()

    fun hideBackButton() = supportActionBar?.apply {
        setDisplayHomeAsUpEnabled(false)
        setHomeAsUpIndicator(R.drawable.left_arrow_icon)
    }

    fun showBackButton() = supportActionBar?.apply {
        setDisplayHomeAsUpEnabled(true)
        setHomeAsUpIndicator(R.drawable.left_arrow_icon)
    }
}