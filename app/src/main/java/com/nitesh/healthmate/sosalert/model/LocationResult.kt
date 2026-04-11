package com.nitesh.healthmate.sosalert.model

import android.location.Location

sealed class LocationResult {
    data object Loading : LocationResult()
    data class Success(val location: Location, val address: String? = null) : LocationResult()
    data class Error(val message: String) : LocationResult()
}

