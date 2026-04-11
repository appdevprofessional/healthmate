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
import com.nitesh.healthmate.R
import com.nitesh.healthmate.activities.LandingActivity
import com.nitesh.healthmate.sosalert.model.LocationResult
import com.nitesh.healthmate.sosalert.model.SmsResult
import com.nitesh.healthmate.sosalert.model.SosStep
import com.nitesh.healthmate.sosalert.repository.LocationRepository
import com.nitesh.healthmate.sosalert.repository.SOSAlertRepository
import com.nitesh.healthmate.sosalert.service.FusedLocationService
import com.nitesh.healthmate.sosalert.service.SmsSender
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase
import com.nitesh.healthmate.sosalert.viewmodel.SOSAlertViewModel
import com.nitesh.healthmate.sosalert.viewmodel.SOSAlertViewModelFactory

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@Suppress("DEPRECATION")
class SOSAlertFragment : Fragment() {

    private var param1: String? = null
    private var param2: String? = null

    private lateinit var viewModel: SOSAlertViewModel

    private lateinit var alertActionButton: Button
    private lateinit var currentLocationValue: TextView

    // Three independent ProgressDialogs – one per SOS step
    private var locationDialog: ProgressDialog? = null
    private var geocoderDialog: ProgressDialog? = null
    private var smsDialog: ProgressDialog? = null

    // -------------------------------------------------------------------------
    // Permission launchers
    // -------------------------------------------------------------------------

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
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
            viewModel.sendSosAlert()
        } else {
            Toast.makeText(
                requireContext(),
                getString(R.string.sos_permission_sms),
                Toast.LENGTH_LONG
            ).show()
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

        val locationService = FusedLocationService(requireContext())
        val locationRepository = LocationRepository(locationService)
        val smsSender = SmsSender(requireContext().applicationContext)
        val repository = SOSAlertRepository(locationRepository, smsSender)
        val useCase = SOSAlertUseCase(repository)
        val factory = SOSAlertViewModelFactory(useCase, requireContext().applicationContext)
        viewModel = ViewModelProvider(this, factory)[SOSAlertViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_s_o_s_alert, container, false)
    }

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

    private fun dismissAllDialogs() {
        if (locationDialog?.isShowing == true) locationDialog?.dismiss()
        if (geocoderDialog?.isShowing == true) geocoderDialog?.dismiss()
        if (smsDialog?.isShowing == true) smsDialog?.dismiss()
    }

    // -------------------------------------------------------------------------
    // Observers
    // -------------------------------------------------------------------------

    private fun setupObservers() {
        viewModel.sosAlertStatus.observe(viewLifecycleOwner) { status ->
            alertActionButton.isEnabled = status
        }

        viewModel.locationResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is LocationResult.Loading -> {
                    currentLocationValue.text = getString(R.string.fetching_location)
                }
                is LocationResult.Success -> {
                    val lat = result.location.latitude
                    val lng = result.location.longitude
                    val coords = getString(R.string.location_format, lat, lng)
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

        // Drive the three ProgressDialogs based on the current SOS step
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
                    activity?.runOnUiThread {
                        dismissAllDialogs()
                        alertActionButton.isEnabled = true
                    }
                }
            }
        }

        viewModel.smsResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is SmsResult.Idle -> { /* nothing extra */ }
                is SmsResult.Sending -> { /* dialogs handled by sosStep */ }
                is SmsResult.Success -> {
                    dismissAllDialogs()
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
        alertActionButton.setOnClickListener {
            requestLocationAndSend()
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
        when {
            hasSmsPermission() -> {
                viewModel.sendSosAlert()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS) -> {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.sos_permission_sms),
                    Toast.LENGTH_LONG
                ).show()
                smsPermissionRequest.launch(Manifest.permission.SEND_SMS)
            }
            else -> smsPermissionRequest.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launchLocationPermissionRequest() {
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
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

