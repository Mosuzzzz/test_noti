package com.example.test_notification

import org.junit.Assert.assertTrue
import org.junit.Test

class CapturedNotificationTest {
    @Test
    fun displayTextContainsPackageTitleAndText() {
        val s = CapturedNotification("k", "com.whatsapp", "Alice", "Hi there", 0L).displayText()
        assertTrue(s.contains("com.whatsapp"))
        assertTrue(s.contains("Alice"))
        assertTrue(s.contains("Hi there"))
    }

    @Test
    fun displayTextHandlesMissingTitle() {
        val s = CapturedNotification("k", "pkg", null, null, 0L).displayText()
        assertTrue(s.contains("(no title)"))
    }
}
