package com.example.servicefirsthometask

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CounterService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var job: Job? = null
    private var counter = 0

    override fun onCreate() {
        super.onCreate()
        createChannel()
        counter = loadCounter()
    }

    override fun onBind(p0: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.v("Service", "onStartCommand intent=$intent, flags=$flags, startId=$startId")

        intent?.getIntExtra("start_value", counter)?.let {
            counter = it
            saveCounter()
        }

        showNotificationForForeground(counter)
        startCounting()

        return START_STICKY
    }

    override fun onDestroy() {
        Log.v("Service", "onDestroy")
        job?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private fun startCounting() {

        if (job != null) return

        job = scope.launch {
            while (isActive) {
                Log.v("Service", "work in progress... $counter")
                delay(1000)
                counter++
                saveCounter()

                updateNotification(counter)
            }
        }.also { job = it }
    }

    private fun updateNotification(value: Int) {
        val manager = NotificationManagerCompat.from(this)
        manager.notify(100, createNotification(value = value))
    }

    private fun showNotificationForForeground(value: Int) {
        val notification = createNotification(
            title = "Counter",
            value = value
        )

        ServiceCompat.startForeground(
            this,
            100,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
    }

    private fun createNotification(
        title: String = "Title",
        value: Int
    ): Notification {
        return NotificationCompat.Builder(this, "COUNTER_CHANNEL_ID")
            .setContentTitle(title)
            .setContentText("Value: $value")
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .build()
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            "COUNTER_CHANNEL_ID",
            "CounterChannel",
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    private fun saveCounter() {
        getSharedPreferences("counter", MODE_PRIVATE)
            .edit()
            .putInt("value", counter)
            .apply()
    }

    private fun loadCounter(): Int {
        return getSharedPreferences("counter", MODE_PRIVATE)
            .getInt("value", 0)
    }
}