package com.nitesh.healthmate.sosalert.utils

/**
 * Utility object for constructing the SOS SMS message body.
 *
 * Kept as a pure, stateless utility so it can be tested independently
 * of Android framework components.
 */
object SosMessageBuilder {

    /**
     * Builds a human-readable SOS alert message.
     *
     * @param lat     Latitude of the sender's current location.
     * @param lng     Longitude of the sender's current location.
     * @param address Geocoded address string. Falls back to raw coordinates when `null`.
     * @return        Formatted SOS message string ready to be sent via SMS.
     */
    fun build(lat: Double, lng: Double, address: String?): String {
        val locationLine = address ?: "Lat: $lat, Lng: $lng"
        return buildString {
            appendLine("🚨 SOS ALERT 🚨")
            appendLine("I need immediate help!")
            appendLine("Location: $locationLine")
            appendLine("Coordinates: $lat, $lng")
            append("Maps: https://maps.google.com/?q=$lat,$lng")
        }
    }
}

