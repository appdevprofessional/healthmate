package com.nitesh.healthmate.sosalert.usecase

import android.location.Location
import com.nitesh.healthmate.sosalert.repository.SOSAlertRepository

/**
 * Use case encapsulating all business operations for the SOS Alert feature.
 *
 * Sits between the ViewModel and the Repository, ensuring that
 * business rules are isolated from both UI state management and data access.
 *
 * Responsibilities:
 * - Delegate location fetching to [SOSAlertRepository]
 * - Delegate address resolution to [SOSAlertRepository]
 * - Delegate SMS sending to [SOSAlertRepository]
 * - Provide alert status to the ViewModel
 */
class SOSAlertUseCase(
    private val repository: SOSAlertRepository
) {

    /**
     * Returns whether the SOS alert feature is enabled.
     */
    fun getSOSAlertStatus(): Boolean = repository.getSOSAlertStatus()

    /**
     * Fetches the device's current GPS location.
     *
     * @param onSuccess Invoked with the resolved [Location].
     * @param onFailure Invoked with the causing [Exception].
     */
    fun fetchCurrentLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.fetchLocation(onSuccess, onFailure)
    }

    /**
     * Resolves a human-readable address from coordinates.
     *
     * @param lat      Latitude.
     * @param lng      Longitude.
     * @param onResult Callback with address string, or `null` if unavailable.
     */
    fun resolveAddress(lat: Double, lng: Double, onResult: (String?) -> Unit) {
        repository.resolveAddress(lat, lng, onResult)
    }

    /**
     * Sends an SOS SMS via the mobile carrier.
     *
     * @param phoneNumber Target number in E.164 format.
     * @param message     Full SMS body.
     * @param onSuccess   Invoked on successful carrier dispatch.
     * @param onFailure   Invoked with the causing [Exception].
     */
    fun     sendSosSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        repository.sendSosSms(phoneNumber, message, onSuccess, onFailure)
    }
}
