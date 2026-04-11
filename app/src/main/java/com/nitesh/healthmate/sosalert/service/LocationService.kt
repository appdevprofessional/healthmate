package com.nitesh.healthmate.sosalert.service

import android.location.Location

interface LocationService {
    fun fetchCurrentLocation(
        onSuccess: (Location) -> Unit,
        onFailure: (Exception) -> Unit
    )
}

