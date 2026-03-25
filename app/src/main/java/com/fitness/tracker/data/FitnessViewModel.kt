package com.fitness.tracker.data

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class FitnessViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = FitnessRepository(application)

    var userProfile by mutableStateOf(repo.getUserProfile())
        private set

    var todayActivity by mutableStateOf(repo.getDailyActivity())
        private set

    var goals by mutableStateOf(repo.getGoals())
        private set

    var waterReminder by mutableStateOf(repo.getWaterReminder())
        private set

    var weekActivities by mutableStateOf(repo.getWeekActivities())
        private set

    var weightHistory by mutableStateOf(repo.getWeightHistory())
        private set

    var appSettings by mutableStateOf(repo.getSettings())
        private set

    var streak by mutableStateOf(repo.getCurrentStreak())
        private set

    var lastAction by mutableStateOf<UndoAction?>(null)
        private set

    var stepCounterAvailable by mutableStateOf(false)
        private set

    var stepCounterRunning by mutableStateOf(false)
        private set

    // Receiver to listen for step updates from the service
    private val stepUpdateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshToday()
        }
    }

    init {
        // Check if step sensor is available
        val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        stepCounterAvailable = stepCounter != null || stepDetector != null

        // Register broadcast receiver for step updates
        val filter = IntentFilter(StepCounterService.ACTION_STEPS_UPDATED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            application.registerReceiver(stepUpdateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            application.registerReceiver(stepUpdateReceiver, filter)
        }
    }

    fun startStepCounter() {
        val context = getApplication<Application>()
        StepCounterService.start(context)
        stepCounterRunning = true
    }

    fun stopStepCounter() {
        val context = getApplication<Application>()
        StepCounterService.stop(context)
        stepCounterRunning = false
        // Reset the initial steps so next start recalibrates
        val prefs = context.getSharedPreferences("step_counter", Context.MODE_PRIVATE)
        prefs.edit().putInt("initial_steps", -1).apply()
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(stepUpdateReceiver)
        } catch (_: Exception) {}
    }

    fun updateProfile(profile: UserProfile) {
        repo.saveUserProfile(profile)
        userProfile = profile
    }

    fun addSteps(steps: Int) {
        repo.addSteps(steps)
        lastAction = UndoAction.StepsAdded(steps)
        refreshToday()
    }

    fun undoLastAction() {
        when (val action = lastAction) {
            is UndoAction.StepsAdded -> {
                repo.removeSteps(action.steps)
                refreshToday()
            }
            is UndoAction.WaterAdded -> {
                repo.removeWater(action.glasses)
                refreshToday()
            }
            is UndoAction.WorkoutAdded -> {
                repo.removeWorkout(action.workoutId)
                refreshToday()
            }
            null -> {}
        }
        lastAction = null
    }

    fun clearLastAction() {
        lastAction = null
    }

    fun addWater(glasses: Int = 1) {
        repo.addWater(glasses)
        lastAction = UndoAction.WaterAdded(glasses)
        refreshToday()
    }

    fun addWorkout(workout: Workout) {
        repo.addWorkout(workout)
        lastAction = UndoAction.WorkoutAdded(workout.id)
        refreshToday()
    }

    fun removeWorkout(workoutId: Long) {
        repo.removeWorkout(workoutId)
        refreshToday()
    }

    fun updateSleep(hours: Float) {
        repo.updateSleep(hours)
        refreshToday()
    }

    fun updateHeartRate(bpm: Int) {
        repo.updateHeartRate(bpm)
        refreshToday()
    }

    fun updateGoals(newGoals: FitnessGoals) {
        repo.saveGoals(newGoals)
        goals = newGoals
        streak = repo.getCurrentStreak()
    }

    fun updateWaterReminder(reminder: WaterReminder) {
        repo.saveWaterReminder(reminder)
        waterReminder = reminder
        val context = getApplication<Application>()
        if (reminder.enabled) {
            WaterReminderScheduler.schedule(context, reminder)
        } else {
            WaterReminderScheduler.cancel(context)
        }
    }

    fun addWeightEntry(weight: Float) {
        val entry = WeightEntry(weight = weight)
        repo.addWeightEntry(entry)
        weightHistory = repo.getWeightHistory()
    }

    fun updateSettings(settings: AppSettings) {
        repo.saveSettings(settings)
        appSettings = settings
    }

    fun getWeeklyWorkoutCount(): Int = repo.getWeeklyWorkoutCount()

    fun getMonthActivities() = repo.getMonthActivities()

    fun refreshToday() {
        todayActivity = repo.getDailyActivity()
        weekActivities = repo.getWeekActivities()
        streak = repo.getCurrentStreak()
    }

    fun checkGoalCompleted(): GoalCompletion? {
        val act = todayActivity
        val g = goals
        return when {
            act.steps >= g.dailySteps && act.steps - 500 < g.dailySteps -> GoalCompletion.STEPS
            act.waterIntake >= g.dailyWaterGlasses && act.waterIntake - 1 < g.dailyWaterGlasses -> GoalCompletion.WATER
            act.caloriesBurned >= g.dailyCalories && act.caloriesBurned - 100 < g.dailyCalories -> GoalCompletion.CALORIES
            else -> null
        }
    }
}

sealed class UndoAction {
    data class StepsAdded(val steps: Int) : UndoAction()
    data class WaterAdded(val glasses: Int) : UndoAction()
    data class WorkoutAdded(val workoutId: Long) : UndoAction()
}

enum class GoalCompletion {
    STEPS, WATER, CALORIES
}
