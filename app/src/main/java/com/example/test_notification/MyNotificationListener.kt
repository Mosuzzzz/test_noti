package com.example.test_notification

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class MyNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        Log.d(TAG, "Listener connected")
        // Pick up notifications that were already showing before we connected.
        try {
            activeNotifications?.forEach { onNotificationPosted(it) }
        } catch (e: SecurityException) {
            Log.w(TAG, "Could not read active notifications", e)
        }
    }

    override fun onListenerDisconnected() {
        Log.d(TAG, "Listener disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        // Use getCharSequence: titles/text are often SpannableStrings, so getString() returns null.
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()

        Log.d(TAG, "From: ${sbn.packageName} | Title: $title | Text: $text")

        NotificationStore.add(
            CapturedNotification(
                key = sbn.key,
                packageName = sbn.packageName,
                title = title,
                text = text,
                postTime = sbn.postTime,
            )
        )
    }

    companion object {
        const val TAG = "NotifListener"
    }
}
