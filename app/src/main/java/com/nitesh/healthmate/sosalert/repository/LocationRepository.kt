package com.nitesh.healthmate.sosalert.repository

import android.location.Location
import com.nitesh.healthmate.sosalert.service.LocationService

class LocationRepository(
    private val locationService: LocationService
) {

    fun getCurrentLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        locationService.fetchCurrentLocation(onSuccess, onFailure)
    }
}

