package com.example.test_notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var grantButton: Button
    private lateinit var adapter: ArrayAdapter<String>
    private var testCounter = 0

    private val onStoreChanged: () -> Unit = { refreshList() }

    private val requestPostPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) postTestNotification()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        statusText = findViewById(R.id.statusText)
        grantButton = findViewById(R.id.grantButton)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        findViewById<ListView>(R.id.notificationList).apply {
            adapter = this@MainActivity.adapter
            emptyView = this@MainActivity.findViewById(R.id.emptyText)
        }

        grantButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        findViewById<Button>(R.id.testButton).setOnClickListener { sendTestNotification() }
        findViewById<Button>(R.id.clearButton).setOnClickListener { NotificationStore.clear() }

        createChannel()
    }

    override fun onStart() {
        super.onStart()
        NotificationStore.addListener(onStoreChanged)
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatus()
    }

    override fun onStop() {
        NotificationStore.removeListener(onStoreChanged)
        super.onStop()
    }

    private fun refreshList() {
        adapter.clear()
        adapter.addAll(NotificationStore.all.map { it.displayText() })
    }

    private fun updatePermissionStatus() {
        val enabled = isListenerEnabled()
        statusText.text = getString(
            if (enabled) R.string.status_enabled else R.string.status_disabled
        )
        grantButton.text = getString(
            if (enabled) R.string.manage_access else R.string.grant_access
        )
    }

    private fun isListenerEnabled(): Boolean {
        val cn = ComponentName(this, MyNotificationListener::class.java)
        return NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName) ||
            Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
                ?.contains(cn.flattenToString()) == true
    }

    private fun sendTestNotification() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPostPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            postTestNotification()
        }
    }

    @Suppress("MissingPermission")
    private fun postTestNotification() {
        testCounter++
        val n = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Test notification #$testCounter")
            .setContentText("Posted by test_notification itself")
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(this).notify(testCounter, n)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Test notifications", NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "test_channel"
    }
}
