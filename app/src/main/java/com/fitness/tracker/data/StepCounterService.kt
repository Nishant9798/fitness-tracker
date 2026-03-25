package com.fitness.tracker.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.fitness.tracker.MainActivity

class StepCounterService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var initialSteps: Int = -1
    private var stepsAtStartOfDay: Int = 0
    private lateinit var repo: FitnessRepository

    companion object {
        const val CHANNEL_ID = "step_counter_channel"
        const val NOTIFICATION_ID = 2001
        const val ACTION_STEPS_UPDATED = "com.fitness.tracker.STEPS_UPDATED"

        fun start(context: Context) {
            val intent = Intent(context, StepCounterService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, StepCounterService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        repo = FitnessRepository(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // Try TYPE_STEP_COUNTER first (counts since reboot, very accurate)
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        // Fallback to TYPE_STEP_DETECTOR if counter not available
        if (stepSensor == null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification(0))

        // Load today's steps already counted
        val todayActivity = repo.getDailyActivity()
        stepsAtStartOfDay = todayActivity.steps

        // Load saved initial sensor value
        val prefs = getSharedPreferences("step_counter", Context.MODE_PRIVATE)
        initialSteps = prefs.getInt("initial_steps", -1)

        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return

        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                // TYPE_STEP_COUNTER gives total steps since last reboot
                val totalStepsSinceReboot = event.values[0].toInt()

                if (initialSteps == -1) {
                    // First reading — save as baseline
                    initialSteps = totalStepsSinceReboot
                    val prefs = getSharedPreferences("step_counter", Context.MODE_PRIVATE)
                    prefs.edit().putInt("initial_steps", initialSteps).apply()
                }

                // Steps walked since we started tracking
                val stepsSinceSensorStart = totalStepsSinceReboot - initialSteps
                val totalTodaySteps = stepsAtStartOfDay + stepsSinceSensorStart

                // Save to repository (set absolute value, not add)
                val activity = repo.getDailyActivity()
                if (totalTodaySteps > activity.steps) {
                    repo.saveDailyActivity(activity.copy(steps = totalTodaySteps))

                    // Update notification
                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(NOTIFICATION_ID, createNotification(totalTodaySteps))

                    // Broadcast so UI can refresh
                    sendBroadcast(Intent(ACTION_STEPS_UPDATED))
                }
            }

            Sensor.TYPE_STEP_DETECTOR -> {
                // TYPE_STEP_DETECTOR fires once per step
                repo.addSteps(1)
                val activity = repo.getDailyActivity()

                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(NOTIFICATION_ID, createNotification(activity.steps))

                sendBroadcast(Intent(ACTION_STEPS_UPDATED))
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Step Counter",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks your steps in the background"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(steps: Int): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val goals = repo.getGoals()

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Fitness Tracker")
            .setContentText("Steps today: $steps / ${goals.dailySteps}")
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
