package com.example.calisthenicsapp.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.calisthenicsapp.MainActivity
import com.example.calisthenicsapp.R

class WorkoutTimerService : Service() {

    companion object {
        const val CHANNEL_ID = "WorkoutTimerChannel"
        const val NOTIFICATION_ID = 101

        const val ACTION_START_TIMER = "START_TIMER"
        const val ACTION_STOP_TIMER = "STOP_TIMER"
        const val ACTION_UPDATE_TIMER = "UPDATE_TIMER"
        
        const val ACTION_ADD_TIME = "ADD_TIME"
        const val ACTION_SUB_TIME = "SUB_TIME"

        const val EXTRA_SECONDS = "EXTRA_SECONDS"
        const val EXTRA_NEXT_ACTION = "EXTRA_NEXT_ACTION"
        
        // Pass callbacks to ViewModel (Hack for simplicity in this project)
        var onAdjustTimer: ((Int) -> Unit)? = null
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            ACTION_START_TIMER -> {
                val seconds = intent.getIntExtra(EXTRA_SECONDS, 0)
                val nextAction = intent.getStringExtra(EXTRA_NEXT_ACTION) ?: "Recupero"
                startForeground(NOTIFICATION_ID, createNotification(seconds, nextAction))
            }
            ACTION_UPDATE_TIMER -> {
                val seconds = intent.getIntExtra(EXTRA_SECONDS, 0)
                val nextAction = intent.getStringExtra(EXTRA_NEXT_ACTION) ?: "Recupero"
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(NOTIFICATION_ID, createNotification(seconds, nextAction))
            }
            ACTION_STOP_TIMER -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_ADD_TIME -> {
                onAdjustTimer?.invoke(15)
            }
            ACTION_SUB_TIME -> {
                onAdjustTimer?.invoke(-15)
            }
        }
        return START_NOT_STICKY
    }

    private fun createNotification(seconds: Int, nextActionText: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val addIntent = Intent(this, WorkoutTimerService::class.java).apply { action = ACTION_ADD_TIME }
        val addPendingIntent = PendingIntent.getService(this, 1, addIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val subIntent = Intent(this, WorkoutTimerService::class.java).apply { action = ACTION_SUB_TIME }
        val subPendingIntent = PendingIntent.getService(this, 2, subIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val targetTime = android.os.SystemClock.elapsedRealtime() + (seconds * 1000L)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentTitle("Recupero")
            .setContentText(nextActionText)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setColor(0xFF39FF14.toInt()) // Neon Lime
            .setUsesChronometer(true)
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(true)
                }
            }
            .setWhen(targetTime)
            .addAction(android.R.drawable.ic_media_rew, "-15s", subPendingIntent)
            .addAction(android.R.drawable.ic_media_ff, "+15s", addPendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Timer Allenamento",
                NotificationManager.IMPORTANCE_HIGH // Per farlo comparire bene in alto (Nowbar/Heads Up)
            ).apply {
                description = "Mostra il timer di recupero durante l'allenamento"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
