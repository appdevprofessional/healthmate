package com.nitesh.healthmate.sosalert.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.telephony.SmsManager

class SmsSender(private val context: Context) : SmsService {

    companion object {
        private const val ACTION_SMS_SENT = "com.nitesh.healthmate.SMS_SENT"
    }

    override fun sendSms(
        phoneNumber: String,
        message: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        try {
            val sentAction = "$ACTION_SMS_SENT.${System.currentTimeMillis()}"
            val sentIntent = PendingIntent.getBroadcast(
                context,
                0,
                Intent(sentAction),
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )

            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    try {
                        context.unregisterReceiver(this)
                    } catch (_: IllegalArgumentException) { }
                    if (resultCode == android.app.Activity.RESULT_OK) {
                        onSuccess()
                    } else {
                        onFailure(Exception("SMS delivery failed with result code: $resultCode"))
                    }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, IntentFilter(sentAction), Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(receiver, IntentFilter(sentAction))
            }

            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            // Split message if needed (SMS limit ~160 chars)
            val parts = smsManager.divideMessage(message)
            if (parts.size == 1) {
                smsManager.sendTextMessage(phoneNumber, null, message, sentIntent, null)
            } else {
                val sentIntents = ArrayList<PendingIntent?>(parts.size)
                sentIntents.add(sentIntent)
                // Remaining parts don't need delivery confirmations for simplicity
                repeat(parts.size - 1) { sentIntents.add(null) }
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, sentIntents, null)
            }
        } catch (e: Exception) {
            onFailure(e)
        }
    }
}


