package com.nitesh.healthmate.sosalert.model

data class Patient(
    val id: String,                          // mandatory
    val name: String? = null,
    val adress: String? = null,
    val mail_id: String? = null,
    val current_lat: Double? = null,
    val current_lng: Double? = null,
    val emergency_cotanct: String? = null,
    val emergency_volunteerName: String? = null
)
