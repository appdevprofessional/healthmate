package com.nitesh.healthmate.sosalert.viewmodel

import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nitesh.healthmate.sosalert.model.LocationResult
import com.nitesh.healthmate.sosalert.model.SmsResult
import com.nitesh.healthmate.sosalert.model.SosStep
import com.nitesh.healthmate.sosalert.usecase.SOSAlertUseCase
import java.util.Locale

class SOSAlertViewModel(
    private val useCase: SOSAlertUseCase,
    private val appContext: Context
) : ViewModel() {

    companion object {
        private const val SOS_PHONE_NUMBER = "+919760415946"
    }

    private val _sosAlertStatus = MutableLiveData<Boolean>()
    val sosAlertStatus: LiveData<Boolean> get() = _sosAlertStatus

    private val _locationResult = MutableLiveData<LocationResult>()
    val locationResult: LiveData<LocationResult> get() = _locationResult

    private val _smsResult = MutableLiveData<SmsResult>(SmsResult.Idle)
    val smsResult: LiveData<SmsResult> get() = _smsResult

    private val _sosStep = MutableLiveData<SosStep>(SosStep.Idle)
    val sosStep: LiveData<SosStep> get() = _sosStep

    fun loadSOSAlertStatus() {
        _sosAlertStatus.value = useCase.getSOSAlertStatus()
    }

    fun fetchLocation() {
        _locationResult.value = LocationResult.Loading

        useCase.fetchCurrentLocation(
            onSuccess = { location ->
                resolveAddress(location.latitude, location.longitude) { address ->
                    _locationResult.postValue(LocationResult.Success(location, address))
                }
            },
            onFailure = { exception ->
                _locationResult.postValue(
                    LocationResult.Error(exception.message ?: "Unknown error occurred")
                )
            }
        )
    }

    /**
     * Full SOS flow: fetch location → resolve address → build message → send SMS.
     * Emits [SosStep] transitions so the Fragment can show/dismiss independent ProgressDialogs.
     */
    fun sendSosAlert() {
        _smsResult.value = SmsResult.Sending
        _locationResult.value = LocationResult.Loading
        _sosStep.value = SosStep.FetchingLocation

        useCase.fetchCurrentLocation(
            onSuccess = { location ->
                _sosStep.postValue(SosStep.ResolvingAddress)
                resolveAddress(location.latitude, location.longitude) { address ->
                    val addressLine = address ?: "Lat: ${location.latitude}, Lng: ${location.longitude}"
                    _locationResult.postValue(LocationResult.Success(location, address))
                    _sosStep.postValue(SosStep.SendingSms)

                    val smsMessage = buildSosMessage(
                        lat = location.latitude,
                        lng = location.longitude,
                        address = addressLine
                    )

                    useCase.sendSosSms(
                        phoneNumber = SOS_PHONE_NUMBER,
                        message = smsMessage,
                        onSuccess = {
                            //_sosStep.postValue(SosStep.Idle)
                            _sosStep.postValue(SosStep.SendingSms)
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

    private fun buildSosMessage(lat: Double, lng: Double, address: String): String {
        return "🚨 SOS ALERT 🚨\n" +
                "I need immediate help!\n" +
                "Location: $address\n" +
                "Coordinates: $lat, $lng\n" +
                "Maps: https://maps.google.com/?q=$lat,$lng"
    }

    private fun resolveAddress(lat: Double, lng: Double, onResult: (String?) -> Unit) {
        if (!Geocoder.isPresent()) {
            onResult(null)
            return
        }
        val geocoder = Geocoder(appContext, Locale.getDefault())
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lng, 1) { addresses ->
                    onResult(addresses.firstOrNull()?.getAddressLine(0))
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                onResult(addresses?.firstOrNull()?.getAddressLine(0))
            }
        } catch (e: Exception) {
            onResult(null)
        }
    }
}

