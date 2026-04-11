package com.nitesh.healthmate.sosalert.userinterface

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LandingActivity
import com.nitesh.healthmate.sosalert.viewmodel.EditEmergencyContactViewModel

/**
 * View layer for the Edit Emergency Contact screen.
 * Pure MVVM View — only handles UI rendering, input reading, and observing ViewModel state.
 */
class EditEmergencyContactFragment : Fragment() {

    private lateinit var viewModel: EditEmergencyContactViewModel

    // Input fields
    private lateinit var volunteerNameEditText: EditText
    private lateinit var contactNumberEditText: EditText
    private lateinit var addressEditText: EditText

    // Inline error TextViews (shown/hidden below each field)
    private lateinit var volunteerNameError: TextView
    private lateinit var contactNumberError: TextView
    private lateinit var addressError: TextView

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[EditEmergencyContactViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_edit_emergency_contact, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as LandingActivity).setTitle("Edit Emergency Contact")

        bindViews(view)
        setupObservers(view)
        setupClickListeners()
    }

    // -------------------------------------------------------------------------
    // View binding
    // -------------------------------------------------------------------------

    private fun bindViews(view: View) {
        volunteerNameEditText   = view.findViewById(R.id.volunteer_name_edit_text)
        contactNumberEditText   = view.findViewById(R.id.contact_number_edit_text)
        addressEditText         = view.findViewById(R.id.address_edit_text)
        volunteerNameError      = view.findViewById(R.id.volunteer_name_error)
        contactNumberError      = view.findViewById(R.id.contact_number_error)
        addressError            = view.findViewById(R.id.address_error)
    }

    // -------------------------------------------------------------------------
    // Observers — render state into UI, no decisions made here
    // -------------------------------------------------------------------------

    private fun setupObservers(view: View) {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->

            // Show/hide inline error messages
            showOrHideError(volunteerNameError,  state.volunteerNameError)
            showOrHideError(contactNumberError,  state.contactNumberError)
            showOrHideError(addressError,        state.addressError)

            // One-shot save success event
            if (state.saved) {
                Snackbar.make(view, getString(R.string.save_details_success), Snackbar.LENGTH_LONG).show()
                viewModel.onSaveEventConsumed()
                // Navigate back after success
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    // -------------------------------------------------------------------------
    // Click listeners
    // -------------------------------------------------------------------------

    private fun setupClickListeners() {
        requireView().findViewById<View>(R.id.save_contact_button).setOnClickListener {
            // Clear stale errors on each attempt
            clearErrors()
            viewModel.onSaveClicked(
                name    = volunteerNameEditText.text?.toString().orEmpty(),
                contact = contactNumberEditText.text?.toString().orEmpty(),
                address = addressEditText.text?.toString().orEmpty()
            )
        }
    }

    /** Shows the [error] text in [errorView] (VISIBLE), or hides it (GONE) when null. */
    private fun showOrHideError(errorView: TextView, error: String?) {
        if (error != null) {
            errorView.text = error
            errorView.visibility = View.VISIBLE
        } else {
            errorView.text = ""
            errorView.visibility = View.GONE
        }
    }

    private fun clearErrors() {
        showOrHideError(volunteerNameError,  null)
        showOrHideError(contactNumberError,  null)
        showOrHideError(addressError,        null)
    }

    companion object {
        /** Factory method for creating a new instance of [EditEmergencyContactFragment]. */
        @JvmStatic
        fun newInstance() = EditEmergencyContactFragment()
    }
}
