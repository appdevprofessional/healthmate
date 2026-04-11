package com.nitesh.healthmate.sosalert.usecase

import android.location.Location
import com.nitesh.healthmate.sosalert.repository.SOSAlertRepository

class SOSAlertUseCase(
    private val repository: SOSAlertRepository
) {

    fun getSOSAlertStatus(): Boolean {
        return repository.getSOSAlertStatus()
    }

    fun fetchCurrentLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.fetchLocation(onSuccess, onFailure)
    }

    fun sendSosSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.sendSosSms(phoneNumber, message, onSuccess, onFailure)
    }
}

