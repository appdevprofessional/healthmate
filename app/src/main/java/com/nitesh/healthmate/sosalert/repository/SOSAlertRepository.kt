package com.nitesh.healthmate.sosalert.repository

import android.location.Location
import com.nitesh.healthmate.sosalert.service.GeocoderService
import com.nitesh.healthmate.sosalert.service.SmsService

/**
 * Central repository for the SOS Alert feature.
 *
 * Acts as the single source of truth that coordinates three data sources:
 * - [LocationRepository]  → GPS location via FusedLocationProvider
 * - [GeocoderService]     → Address resolution from coordinates
 * - [SmsService]          → SMS dispatch via the mobile carrier
 *
 * All callback-based results are forwarded directly to the caller (UseCase layer).
 * No business logic lives here — only data access orchestration.
 */
class SOSAlertRepository(
    private val locationRepository: LocationRepository,
    private val smsService: SmsService,
    private val geocoderService: GeocoderService
) {

    /**
     * Returns whether the SOS alert feature is currently active/enabled.
     * TODO: Replace with a real persistence check (e.g. SharedPreferences / Room).
     */
    fun getSOSAlertStatus(): Boolean = true

    /**
     * Fetches the device's current GPS location.
     *
     * @param onSuccess Invoked with the [Location] object on success.
     * @param onFailure Invoked with the causing [Exception] on failure.
     */
    fun fetchLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        locationRepository.getCurrentLocation(onSuccess, onFailure)
    }

    /**
     * Resolves a human-readable address from the given coordinates.
     *
     * @param lat      Latitude.
     * @param lng      Longitude.
     * @param onResult Callback with the address string, or `null` if unavailable.
     */
    fun resolveAddress(lat: Double, lng: Double, onResult: (String?) -> Unit) {
        geocoderService.resolveAddress(lat, lng, onResult)
    }

    /**
     * Sends an SOS SMS to the specified phone number.
     *
     * @param phoneNumber Target phone number (E.164 format recommended).
     * @param message     Full message body to send.
     * @param onSuccess   Invoked when the SMS is confirmed sent by the carrier.
     * @param onFailure   Invoked with the causing [Exception] on failure.
     */
    fun sendSosSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        smsService.sendSms(phoneNumber, message, onSuccess, onFailure)
    }
}
