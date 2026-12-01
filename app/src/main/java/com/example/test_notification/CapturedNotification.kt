package com.example.test_notification

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A plain snapshot of a notification posted by some app. */
data class CapturedNotification(
    val key: String,
    val packageName: String,
    val title: String?,
    val text: String?,
    val postTime: Long,
) {
    fun displayText(): String {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(postTime))
        return buildString {
            append("[$time] $packageName\n")
            append(title ?: "(no title)")
            if (!text.isNullOrBlank()) append("\n").append(text)
        }
    }
}
