package com.example.test_notification

import android.content.ComponentName
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end check that [MyNotificationListener] receives notifications posted by
 * ANOTHER app. The notification is posted by the shell user (package com.android.shell)
 * via `cmd notification post`, so it does not come from our own package.
 */
@RunWith(AndroidJUnit4::class)
class NotificationListenerTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val component =
        ComponentName(context, MyNotificationListener::class.java).flattenToString()
    private val tag = "nltest_${System.currentTimeMillis()}"

    private fun shell(cmd: String): String =
        instrumentation.uiAutomation.executeShellCommand(cmd).use { pfd ->
            java.io.FileInputStream(pfd.fileDescriptor).bufferedReader().readText()
        }

    @Before
    fun grantListenerAccess() {
        shell("cmd notification allow_listener $component")
        NotificationStore.clear()
    }

    @After
    fun cleanup() {
        shell("cmd notification cancel $tag")
    }

    @Test
    fun readsNotificationPostedByAnotherApp() {
        val title = "HelloFromShell"
        val text = "Message_$tag"

        // Posts as package "com.android.shell" -> a different app than ours.
        // Note: executeShellCommand does not use a shell, so arguments must not contain spaces/quotes.
        shell("cmd notification post -t $title $tag $text")

        val captured = waitFor(10_000) {
            NotificationStore.all.firstOrNull { it.text == text }
        }

        assertNotNull("Listener did not receive the notification from the other app", captured)
        assertEquals("com.android.shell", captured!!.packageName)
        assertEquals(title, captured.title)
        assertEquals(text, captured.text)
    }

    private fun <T> waitFor(timeoutMs: Long, check: () -> T?): T? {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < end) {
            check()?.let { return it }
            SystemClock.sleep(200)
        }
        return check()
    }
}
