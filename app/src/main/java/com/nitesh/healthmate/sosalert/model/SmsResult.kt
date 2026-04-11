package com.nitesh.healthmate.sosalert.model

sealed class SmsResult {
    data object Idle : SmsResult()
    data object Sending : SmsResult()
    data class Success(val message: String) : SmsResult()
    data class Error(val message: String) : SmsResult()
}

