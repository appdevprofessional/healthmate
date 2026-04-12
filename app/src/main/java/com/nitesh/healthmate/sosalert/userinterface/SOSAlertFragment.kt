package com.nitesh.healthmate.sosalert.userinterface

import android.Manifest
import android.app.ProgressDialog
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LandingActivity
import com.nitesh.healthmate.common.DataStore
import com.nitesh.healthmate.sosalert.model.LocationResult
import com.nitesh.healthmate.sosalert.model.SmsResult
import com.nitesh.healthmate.sosalert.model.SosStep
import com.nitesh.healthmate.sosalert.repository.LocationRepository
import com.nitesh.healthmate.sosalert.repository.SOSAlertRepository
import com.nitesh.healthmate.sosalert.service.FusedLocationService
import com.nitesh.healthmate.sosalert.service.GeocoderService
import com.nitesh.healthmate.sosalert.service.SmsSender
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase
import com.nitesh.healthmate.sosalert.viewmodel.SOSAlertViewModel
import com.nitesh.healthmate.sosalert.viewmodel.SOSAlertViewModelFactory

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * View layer for the SOS Alert feature.
 *
 * Responsibilities (pure MVVM View):
 * - Inflate and bind UI views
 * - Observe [SOSAlertViewModel] state streams
 * - Render state into UI components (TextViews, Buttons, Dialogs)
 * - Forward user interactions (button clicks) to the ViewModel
 * - Request runtime permissions before triggering the SOS flow
 *
 * Does NOT:
 * - Contain any business logic
 * - Directly access location, geocoder, or SMS APIs
 * - Make decisions about the SOS flow — it only reacts to ViewModel state
 */
@Suppress("DEPRECATION")
class SOSAlertFragment : Fragment() {

    private var param1: String? = null
    private var param2: String? = null

    private lateinit var viewModel: SOSAlertViewModel

    private lateinit var alertActionButton: Button
    private lateinit var currentLocationValue: TextView

    /** Progress dialog shown while GPS coordinates are being fetched. */
    private var locationDialog: ProgressDialog? = null

    /** Progress dialog shown while the Geocoder is resolving the address. */
    private var geocoderDialog: ProgressDialog? = null

    /** Progress dialog shown while the SMS is being dispatched to the carrier. */
    private var smsDialog: ProgressDialog? = null

    // -------------------------------------------------------------------------
    // Permission launchers
    // -------------------------------------------------------------------------

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestSmsPermissionThenSend()
        } else {
            Toast.makeText(
                requireContext(),
                "Location permission is required for SOS alerts",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private val smsPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.sendSosAlert(context?.let { DataStore.getPatient(it)?.emergency_cotanct })
    } else {
            Toast.makeText(requireContext(), getString(R.string.sos_permission_sms), Toast.LENGTH_LONG).show()
        }
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        // Dependency wiring — in a production app this would live in a DI module (Hilt/Koin)
        val appContext = requireContext().applicationContext
        val locationService = FusedLocationService(requireContext())
        val locationRepository = LocationRepository(locationService)
        val smsSender = SmsSender(appContext)
        val geocoderService = GeocoderService(appContext)
        val repository = SOSAlertRepository(locationRepository, smsSender, geocoderService)
        val useCase = SOSAlertUseCase(repository)
        val factory = SOSAlertViewModelFactory(useCase)
        viewModel = ViewModelProvider(this, factory)[SOSAlertViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_s_o_s_alert, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as LandingActivity).title = "SOS assistance"

        alertActionButton = view.findViewById(R.id.alert_action_button)
        currentLocationValue = view.findViewById(R.id.current_location_value)

        setupDialogs()
        setupObservers()
        setupClickListeners()

        viewModel.loadSOSAlertStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Prevent window leaks when the fragment is destroyed mid-flow
        dismissAllDialogs()
    }

    // -------------------------------------------------------------------------
    // Dialogs
    // -------------------------------------------------------------------------

    private fun setupDialogs() {
        locationDialog = ProgressDialog(requireContext()).apply {
            setMessage("Fetching location...")
            setCancelable(false)
            isIndeterminate = true
        }
        geocoderDialog = ProgressDialog(requireContext()).apply {
            setMessage("Resolving address...")
            setCancelable(false)
            isIndeterminate = true
        }
        smsDialog = ProgressDialog(requireContext()).apply {
            setMessage("Sending SOS alert...")
            setCancelable(false)
            isIndeterminate = true
        }
    }

    /** Safely dismisses all dialogs — only if they are currently showing. */
    private fun dismissAllDialogs() {
        if (locationDialog?.isShowing == true) locationDialog?.dismiss()
        if (geocoderDialog?.isShowing == true) geocoderDialog?.dismiss()
        if (smsDialog?.isShowing == true) smsDialog?.dismiss()
    }

    // -------------------------------------------------------------------------
    // Observers — pure render logic, no business decisions
    // -------------------------------------------------------------------------

    private fun setupObservers() {
        // Enable/disable the SOS button based on feature status
        viewModel.sosAlertStatus.observe(viewLifecycleOwner) { enabled ->
            alertActionButton.isEnabled = enabled
        }

        // Update the "Current location" label as the pipeline progresses
        viewModel.locationResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is LocationResult.Loading -> {
                    currentLocationValue.text = getString(R.string.fetching_location)
                }
                is LocationResult.Success -> {
                    val coords = getString(
                        R.string.location_format,
                        result.location.latitude,
                        result.location.longitude
                    )
                    currentLocationValue.text = if (result.address != null) {
                        "${result.address}\n$coords"
                    } else {
                        coords
                    }
                }
                is LocationResult.Error -> {
                    currentLocationValue.text = getString(R.string.location_unavailable)
                }
            }
        }

        // Each SOS step maps 1-to-1 with a dedicated progress dialog
        viewModel.sosStep.observe(viewLifecycleOwner) { step ->
            when (step) {
                is SosStep.FetchingLocation -> {
                    dismissAllDialogs()
                    alertActionButton.isEnabled = false
                    locationDialog?.show()
                }
                is SosStep.ResolvingAddress -> {
                    dismissAllDialogs()
                    alertActionButton.isEnabled = false
                    geocoderDialog?.show()
                }
                is SosStep.SendingSms -> {
                    dismissAllDialogs()
                    alertActionButton.isEnabled = false
                }
                is SosStep.Idle -> {
                    // Guaranteed to run on main thread via runOnUiThread in case
                    // postValue delivery races with window state changes
                    activity?.runOnUiThread {
                        dismissAllDialogs()
                        alertActionButton.isEnabled = true
                    }
                }
            }
        }

        // Final result — show toast feedback only, dialogs already handled by sosStep
        viewModel.smsResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is SmsResult.Idle,
                is SmsResult.Sending -> { /* handled by sosStep observer */ }
                is SmsResult.Success -> {
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                }
                is SmsResult.Error -> {
                    Toast.makeText(
                        requireContext(),
                        "${getString(R.string.sos_send_failed)}: ${result.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Click handling & permissions
    // -------------------------------------------------------------------------

    private fun setupClickListeners() {
        alertActionButton.setOnClickListener { requestLocationAndSend() }

        requireView().findViewById<View>(R.id.edit_emergency_contact_button).setOnClickListener {
            findNavController().navigate(R.id.action_sos_to_edit_emergency_contact)
        }
    }

    private fun requestLocationAndSend() {
        when {
            hasLocationPermission() -> requestSmsPermissionThenSend()
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                Toast.makeText(
                    requireContext(),
                    "Location permission is needed to send your position in the SOS alert.",
                    Toast.LENGTH_LONG
                ).show()
                launchLocationPermissionRequest()
            }
            else -> launchLocationPermissionRequest()
        }
    }

    private fun requestSmsPermissionThenSend() {
        val mobileNumber  = context?.let { DataStore.getPatient(it) }?.emergency_cotanct
        when {
            hasSmsPermission() -> viewModel.sendSosAlert(mobileNumber)
            shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS) -> {
                Toast.makeText(requireContext(), getString(R.string.sos_permission_sms), Toast.LENGTH_LONG).show()
                smsPermissionRequest.launch(Manifest.permission.SEND_SMS)
            }
            else -> smsPermissionRequest.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private fun hasSmsPermission() =
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    private fun launchLocationPermissionRequest() {
        locationPermissionRequest.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SOSAlertFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
