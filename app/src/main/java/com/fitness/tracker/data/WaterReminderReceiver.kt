package com.fitness.tracker.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class WaterReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val channelId = "water_reminder"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Water Reminder", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Reminds you to drink water"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Time to Hydrate!")
            .setContentText("Don't forget to drink a glass of water.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val repo = FitnessRepository(context)
            // Restart water reminders
            val reminder = repo.getWaterReminder()
            if (reminder.enabled) {
                WaterReminderScheduler.schedule(context, reminder)
            }
            // Restart step counter (reset baseline since reboot resets sensor)
            val stepPrefs = context.getSharedPreferences("step_counter", Context.MODE_PRIVATE)
            stepPrefs.edit().putInt("initial_steps", -1).apply()
            StepCounterService.start(context)
        }
    }
}
