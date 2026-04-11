package com.nitesh.healthmate.sosalert.repository

import android.location.Location
import com.nitesh.healthmate.sosalert.service.SmsService

class SOSAlertRepository(
    private val locationRepository: LocationRepository,
    private val smsService: SmsService
) {

    fun getSOSAlertStatus(): Boolean {
        // Dummy implementation
        return true
    }

    fun fetchLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        locationRepository.getCurrentLocation(onSuccess, onFailure)
    }

    fun sendSosSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        smsService.sendSms(phoneNumber, message, onSuccess, onFailure)
    }
}

