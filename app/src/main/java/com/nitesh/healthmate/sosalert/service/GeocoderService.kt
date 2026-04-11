package com.nitesh.healthmate.sosalert.service

import android.content.Context
import android.location.Geocoder
import android.os.Build
import java.util.Locale

/**
 * Service responsible for converting geographic coordinates (lat/lng)
 * into a human-readable address string using the Android [Geocoder] API.
 *
 * Abstracts the platform API and handles both the modern (API 33+)
 * asynchronous listener and the legacy synchronous call.
 */
class GeocoderService(private val context: Context) {

    /**
     * Resolves a human-readable address from the given [lat]/[lng] coordinates.
     *
     * - On Android 13+ (API 33): uses the non-blocking [Geocoder.getFromLocation] listener.
     * - On older APIs: falls back to the deprecated synchronous call.
     * - If [Geocoder] is unavailable or an exception occurs, [onResult] receives `null`.
     *
     * @param lat      Latitude of the location.
     * @param lng      Longitude of the location.
     * @param onResult Callback invoked with the first address line, or `null` on failure.
     */
    fun resolveAddress(lat: Double, lng: Double, onResult: (String?) -> Unit) {
        if (!Geocoder.isPresent()) {
            onResult(null)
            return
        }
        val geocoder = Geocoder(context, Locale.getDefault())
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

