package com.example.smsanalyzer

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SmsMessage(
    val sender: String,
    val body: String,
    val timestamp: Long
) {
    // Human-readable date, e.g. "May 31, 14:22"
    fun formattedDate(): String {
        val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    // Tag the message type based on simple keyword rules
    fun tag(): String = when {
        body.lowercase().contains("otp") ||
        body.lowercase().contains("verification code") ||
        body.lowercase().contains("your code is") -> "🔐 OTP"

        listOf("offer", "deal", "win", "free", "discount", "promo", "sale")
            .any { body.lowercase().contains(it) } -> "🏷️ Promo"

        else -> "💬 General"
    }
}
