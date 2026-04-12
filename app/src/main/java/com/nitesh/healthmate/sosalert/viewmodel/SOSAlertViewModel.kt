package com.nitesh.healthmate.sosalert.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.sosalert.model.LocationResult
import com.nitesh.healthmate.sosalert.model.SmsResult
import com.nitesh.healthmate.sosalert.model.SosStep
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase
import com.nitesh.healthmate.sosalert.utils.SosMessageBuilder

/**
 * ViewModel for the SOS Alert screen.
 *
 * Responsibilities (MVVM View-layer contract):
 * - Exposes immutable [LiveData] streams for the Fragment to observe
 * - Orchestrates the full SOS flow: Location → Address → SMS
 * - Emits [SosStep] transitions to drive step-specific progress dialogs
 * - Emits [LocationResult] for real-time location display updates
 * - Emits [SmsResult] for final success / error feedback to the user
 *
 * Does NOT:
 * - Reference Android [android.content.Context] (except through the UseCase)
 * - Contain Geocoder, SmsManager, or any platform data-access code
 * - Know anything about Views, Dialogs, or Fragments
 */
class SOSAlertViewModel(
    private val useCase: SOSAlertUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "SOSAlertViewModel"
        /** E.164-formatted SOS target phone number. */
        private const val SOS_PHONE_NUMBER = "+919760415946"
    }

    // -------------------------------------------------------------------------
    // State streams
    // -------------------------------------------------------------------------

    private val _sosAlertStatus = MutableLiveData<Boolean>()
    /** Whether the SOS alert feature is currently active/enabled. */
    val sosAlertStatus: LiveData<Boolean> get() = _sosAlertStatus

    private val _locationResult = MutableLiveData<LocationResult>()
    /**
     * Location fetch + geocoder result.
     * Used to update the "Current location" TextView in the Fragment.
     */
    val locationResult: LiveData<LocationResult> get() = _locationResult

    private val _smsResult = MutableLiveData<SmsResult>(SmsResult.Idle)
    /**
     * Final outcome of the SMS dispatch.
     * The Fragment observes this to show success/error toasts.
     */
    val smsResult: LiveData<SmsResult> get() = _smsResult

    private val _sosStep = MutableLiveData<SosStep>(SosStep.Idle)
    /**
     * Current step in the SOS pipeline.
     * The Fragment maps each step to a dedicated [android.app.ProgressDialog].
     *
     * Flow: [SosStep.Idle] → [SosStep.FetchingLocation] →
     *        [SosStep.ResolvingAddress] → [SosStep.SendingSms] → [SosStep.Idle]
     */
    val sosStep: LiveData<SosStep> get() = _sosStep

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    /**
     * Loads and emits the current SOS alert enabled status.
     * Called once when the Fragment's view is created.
     */
    fun loadSOSAlertStatus() {
        _sosAlertStatus.value = useCase.getSOSAlertStatus()
    }

    /**
     * Executes the full SOS pipeline:
     *
     * 1. **FetchingLocation** — requests current GPS coordinates via [SOSAlertUseCase].
     * 2. **ResolvingAddress** — converts coordinates to a readable address via [SOSAlertUseCase].
     * 3. **SendingSms**       — dispatches the SOS SMS via [SOSAlertUseCase].
     * 4. **Idle**             — resets step state; [smsResult] carries the final outcome.
     *
     * Each step transition is posted to [sosStep] so the Fragment can show/dismiss
     * the corresponding progress dialog without containing any business logic itself.
     */
    fun sendSosAlert(mobileNumber: String?) {
        _smsResult.value = SmsResult.Sending
        _locationResult.value = LocationResult.Loading
        _sosStep.value = SosStep.FetchingLocation

        useCase.fetchCurrentLocation(
            onSuccess = { location ->
                _sosStep.postValue(SosStep.ResolvingAddress)

                useCase.resolveAddress(location.latitude, location.longitude) { address ->
                    _locationResult.postValue(LocationResult.Success(location, address))
                    _sosStep.postValue(SosStep.SendingSms)

                    val message = SosMessageBuilder.build(
                        lat = location.latitude,
                        lng = location.longitude,
                        address = address
                    )

                    useCase.sendSosSms(
                        phoneNumber = mobileNumber?: SOS_PHONE_NUMBER,
                        message = message,
                        onSuccess = {
                            _sosStep.postValue(SosStep.Idle)
                            _smsResult.postValue(SmsResult.Success("SOS alert sent to $SOS_PHONE_NUMBER"))
                        },
                        onFailure = { exception ->
                            _sosStep.postValue(SosStep.Idle)
                            _smsResult.postValue(
                                SmsResult.Error(exception.message ?: "Failed to send SOS SMS")
                            )
                        }
                    )
                }
            },
            onFailure = { exception ->
                val errMsg = exception.message ?: "Unknown error occurred"
                _locationResult.postValue(LocationResult.Error(errMsg))
                _sosStep.postValue(SosStep.Idle)
                _smsResult.postValue(SmsResult.Error("Location error: $errMsg"))
            }
        )
    }
}
