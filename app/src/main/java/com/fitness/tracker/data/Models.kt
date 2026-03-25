package com.fitness.tracker.data

import java.time.LocalDate

data class UserProfile(
    val name: String = "",
    val age: Int = 25,
    val weight: Float = 70f,
    val height: Float = 170f,
    val gender: String = "Male"
)

data class DailyActivity(
    val date: String = LocalDate.now().toString(),
    val steps: Int = 0,
    val caloriesBurned: Int = 0,
    val waterIntake: Int = 0,
    val workouts: List<Workout> = emptyList(),
    val sleepHours: Float = 0f,
    val heartRate: Int = 0
)

data class Workout(
    val id: Long = System.currentTimeMillis(),
    val name: String = "",
    val type: String = "Cardio",
    val durationMinutes: Int = 0,
    val caloriesBurned: Int = 0,
    val notes: String = ""
)

data class FitnessGoals(
    val dailySteps: Int = 10000,
    val dailyCalories: Int = 500,
    val dailyWaterGlasses: Int = 8,
    val weeklyWorkouts: Int = 5,
    val targetWeight: Float = 65f,
    val dailySleepHours: Float = 8f
)

data class WaterReminder(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 60,
    val startHour: Int = 8,
    val endHour: Int = 22
)

data class WeightEntry(
    val date: String = LocalDate.now().toString(),
    val weight: Float = 0f
)

data class AppSettings(
    val darkMode: Boolean = false,
    val onboardingComplete: Boolean = false
)
