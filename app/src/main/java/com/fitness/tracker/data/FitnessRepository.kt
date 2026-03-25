package com.fitness.tracker.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate

class FitnessRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("fitness_data", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUserProfile(profile: UserProfile) {
        prefs.edit().putString("user_profile", gson.toJson(profile)).apply()
    }

    fun getUserProfile(): UserProfile {
        val json = prefs.getString("user_profile", null) ?: return UserProfile()
        return gson.fromJson(json, UserProfile::class.java)
    }

    fun saveDailyActivity(activity: DailyActivity) {
        val activities = getAllActivities().toMutableMap()
        activities[activity.date] = activity
        prefs.edit().putString("daily_activities", gson.toJson(activities)).apply()
    }

    fun getDailyActivity(date: String = LocalDate.now().toString()): DailyActivity {
        val activities = getAllActivities()
        return activities[date] ?: DailyActivity(date = date)
    }

    private fun getAllActivities(): Map<String, DailyActivity> {
        val json = prefs.getString("daily_activities", null) ?: return emptyMap()
        val type = object : TypeToken<Map<String, DailyActivity>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getWeekActivities(): List<DailyActivity> {
        val today = LocalDate.now()
        return (0..6).map { days ->
            val date = today.minusDays(days.toLong()).toString()
            getDailyActivity(date)
        }.reversed()
    }

    fun getMonthActivities(): List<DailyActivity> {
        val today = LocalDate.now()
        return (0..29).map { days ->
            val date = today.minusDays(days.toLong()).toString()
            getDailyActivity(date)
        }.reversed()
    }

    fun saveGoals(goals: FitnessGoals) {
        prefs.edit().putString("fitness_goals", gson.toJson(goals)).apply()
    }

    fun getGoals(): FitnessGoals {
        val json = prefs.getString("fitness_goals", null) ?: return FitnessGoals()
        return gson.fromJson(json, FitnessGoals::class.java)
    }

    fun saveWaterReminder(reminder: WaterReminder) {
        prefs.edit().putString("water_reminder", gson.toJson(reminder)).apply()
    }

    fun getWaterReminder(): WaterReminder {
        val json = prefs.getString("water_reminder", null) ?: return WaterReminder()
        return gson.fromJson(json, WaterReminder::class.java)
    }

    fun addSteps(steps: Int) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(steps = activity.steps + steps))
    }

    fun addWater(glasses: Int = 1) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(waterIntake = activity.waterIntake + glasses))
    }

    fun removeWater(glasses: Int = 1) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(waterIntake = (activity.waterIntake - glasses).coerceAtLeast(0)))
    }

    fun removeSteps(steps: Int) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(steps = (activity.steps - steps).coerceAtLeast(0)))
    }

    fun addWorkout(workout: Workout) {
        val activity = getDailyActivity()
        val updatedWorkouts = activity.workouts + workout
        val totalCalories = updatedWorkouts.sumOf { it.caloriesBurned }
        saveDailyActivity(activity.copy(workouts = updatedWorkouts, caloriesBurned = totalCalories))
    }

    fun removeWorkout(workoutId: Long) {
        val activity = getDailyActivity()
        val updatedWorkouts = activity.workouts.filter { it.id != workoutId }
        val totalCalories = updatedWorkouts.sumOf { it.caloriesBurned }
        saveDailyActivity(activity.copy(workouts = updatedWorkouts, caloriesBurned = totalCalories))
    }

    fun updateSleep(hours: Float) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(sleepHours = hours))
    }

    fun updateHeartRate(bpm: Int) {
        val activity = getDailyActivity()
        saveDailyActivity(activity.copy(heartRate = bpm))
    }

    fun getWeeklyWorkoutCount(): Int {
        return getWeekActivities().sumOf { it.workouts.size }
    }

    // Weight history
    fun addWeightEntry(entry: WeightEntry) {
        val entries = getWeightHistory().toMutableList()
        entries.removeAll { it.date == entry.date }
        entries.add(entry)
        prefs.edit().putString("weight_history", gson.toJson(entries)).apply()
    }

    fun getWeightHistory(): List<WeightEntry> {
        val json = prefs.getString("weight_history", null) ?: return emptyList()
        val type = object : TypeToken<List<WeightEntry>>() {}.type
        return gson.fromJson(json, type)
    }

    // Streak calculation
    fun getCurrentStreak(): Int {
        val today = LocalDate.now()
        var streak = 0
        val goals = getGoals()
        for (i in 0..365) {
            val date = today.minusDays(i.toLong()).toString()
            val act = getDailyActivity(date)
            val stepsOk = act.steps >= goals.dailySteps
            val waterOk = act.waterIntake >= goals.dailyWaterGlasses
            if (stepsOk || waterOk) {
                streak++
            } else {
                if (i == 0) continue // today might not be done yet
                break
            }
        }
        return streak
    }

    // App settings
    fun saveSettings(settings: AppSettings) {
        prefs.edit().putString("app_settings", gson.toJson(settings)).apply()
    }

    fun getSettings(): AppSettings {
        val json = prefs.getString("app_settings", null) ?: return AppSettings()
        return gson.fromJson(json, AppSettings::class.java)
    }
}
