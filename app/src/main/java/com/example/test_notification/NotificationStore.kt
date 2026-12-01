package com.example.test_notification

import android.os.Handler
import android.os.Looper
import java.util.concurrent.CopyOnWriteArrayList

/**
 * In-memory store shared between [MyNotificationListener] and [MainActivity].
 * Newest notifications are first. Listeners are notified on the main thread.
 */
object NotificationStore {
    private const val MAX_ITEMS = 200

    private val items = CopyOnWriteArrayList<CapturedNotification>()
    private val listeners = CopyOnWriteArrayList<() -> Unit>()
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    val all: List<CapturedNotification> get() = items.sortedByDescending { it.postTime }

    @Synchronized
    fun add(n: CapturedNotification) {
        // Replace an updated notification with the same key instead of duplicating it.
        items.removeAll { it.key == n.key }
        items.add(0, n)
        while (items.size > MAX_ITEMS) items.removeAt(items.size - 1)
        notifyListeners()
    }

    @Synchronized
    fun clear() {
        items.clear()
        notifyListeners()
    }

    fun addListener(l: () -> Unit) { listeners.add(l) }
    fun removeListener(l: () -> Unit) { listeners.remove(l) }

    private fun notifyListeners() {
        mainHandler.post { listeners.forEach { it() } }
    }
}
