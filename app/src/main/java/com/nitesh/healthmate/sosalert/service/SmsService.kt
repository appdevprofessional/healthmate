package com.nitesh.healthmate.sosalert.service

interface SmsService {
    fun sendSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    )
}

