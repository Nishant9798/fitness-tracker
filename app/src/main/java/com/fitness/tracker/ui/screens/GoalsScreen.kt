package com.fitness.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.data.FitnessGoals
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(viewModel: FitnessViewModel) {
    val goals = viewModel.goals
    val isDark = viewModel.appSettings.darkMode
    val cardBg = if (isDark) DarkCardBg else Color.White
    var dailySteps by remember { mutableStateOf(goals.dailySteps.toString()) }
    var dailyCalories by remember { mutableStateOf(goals.dailyCalories.toString()) }
    var dailyWater by remember { mutableStateOf(goals.dailyWaterGlasses.toString()) }
    var weeklyWorkouts by remember { mutableStateOf(goals.weeklyWorkouts.toString()) }
    var targetWeight by remember { mutableStateOf(goals.targetWeight.toString()) }
    var dailySleep by remember { mutableStateOf(goals.dailySleepHours.toString()) }
    var saved by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(GreenGradientStart, GreenGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg), startY = 0f, endY = 400f))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Text("Goals", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Set your fitness targets", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Progress Summary
            val activity = viewModel.todayActivity
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Green60.copy(alpha = 0.12f)),
                colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(GreenGradientStart, GreenGradientEnd))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.TrendingUp, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Today's Progress", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    GoalProgressRow("Steps", activity.steps, goals.dailySteps, GreenGradientStart, GreenGradientEnd, if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface, isDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    GoalProgressRow("Calories", activity.caloriesBurned, goals.dailyCalories, OrangeGradientStart, OrangeGradientEnd, if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface, isDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    GoalProgressRow("Water", activity.waterIntake, goals.dailyWaterGlasses, BlueGradientStart, BlueGradientEnd, if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface, isDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    GoalProgressRow("Workouts", viewModel.getWeeklyWorkoutCount(), goals.weeklyWorkouts, PurpleGradientStart, PurpleGradientEnd, if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface, isDark)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Edit Goals", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            GoalInputCard(Icons.Outlined.DirectionsWalk, "Daily Steps", dailySteps, { dailySteps = it.filter { c -> c.isDigit() }; saved = false }, "steps", GreenGradientStart, GreenGradientEnd, if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface, listOf("5000", "8000", "10000", "15000"), { dailySteps = it; saved = false }, isDark = isDark)
            Spacer(modifier = Modifier.height(12.dp))
            GoalInputCard(Icons.Outlined.LocalFireDepartment, "Daily Calories", dailyCalories, { dailyCalories = it.filter { c -> c.isDigit() }; saved = false }, "kcal", OrangeGradientStart, OrangeGradientEnd, if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface, listOf("300", "500", "700", "1000"), { dailyCalories = it; saved = false }, isDark = isDark)
            Spacer(modifier = Modifier.height(12.dp))
            GoalInputCard(Icons.Outlined.WaterDrop, "Daily Water", dailyWater, { dailyWater = it.filter { c -> c.isDigit() }; saved = false }, "glasses", BlueGradientStart, BlueGradientEnd, if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface, listOf("6", "8", "10", "12"), { dailyWater = it; saved = false }, isDark = isDark)
            Spacer(modifier = Modifier.height(12.dp))
            GoalInputCard(Icons.Outlined.FitnessCenter, "Weekly Workouts", weeklyWorkouts, { weeklyWorkouts = it.filter { c -> c.isDigit() }; saved = false }, "per week", PurpleGradientStart, PurpleGradientEnd, if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface, listOf("3", "4", "5", "7"), { weeklyWorkouts = it; saved = false }, isDark = isDark)
            Spacer(modifier = Modifier.height(12.dp))
            GoalInputCard(Icons.Outlined.Bedtime, "Daily Sleep", dailySleep, { dailySleep = it; saved = false }, "hours", Color(0xFF5C6BC0), Color(0xFF7986CB), if (isDark) Color(0xFF5C6BC0).copy(alpha = 0.15f) else Color(0xFFE8EAF6), listOf("6", "7", "8", "9"), { dailySleep = it; saved = false }, isDark = isDark)
            Spacer(modifier = Modifier.height(12.dp))
            GoalInputCard(Icons.Outlined.MonitorWeight, "Target Weight", targetWeight, { targetWeight = it; saved = false }, "kg", Color(0xFFE53935), Red80, if (isDark) Red80.copy(alpha = 0.15f) else RedSurface, emptyList(), {}, isDecimal = true, isDark = isDark)

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.updateGoals(FitnessGoals(dailySteps = dailySteps.toIntOrNull() ?: 10000, dailyCalories = dailyCalories.toIntOrNull() ?: 500, dailyWaterGlasses = dailyWater.toIntOrNull() ?: 8, weeklyWorkouts = weeklyWorkouts.toIntOrNull() ?: 5, targetWeight = targetWeight.toFloatOrNull() ?: 65f, dailySleepHours = dailySleep.toFloatOrNull() ?: 8f))
                    saved = true
                },
                modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Green60),
                shape = RoundedCornerShape(16.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Goals", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (saved) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = if (isDark) Green40.copy(alpha = 0.2f) else GreenSurface) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Green60, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Goals saved!", color = Green60, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun GoalProgressRow(label: String, current: Int, target: Int, gradientStart: Color, gradientEnd: Color, surfaceColor: Color, isDark: Boolean) {
    val progress = if (target > 0) current.toFloat() / target else 0f
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$current", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = gradientStart)
                Text(" / $target", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(surfaceColor)) {
            Box(modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(7.dp).clip(RoundedCornerShape(4.dp)).background(Brush.horizontalGradient(listOf(gradientStart, gradientEnd))))
        }
    }
}

@Composable
fun GoalInputCard(icon: ImageVector, title: String, value: String, onValueChange: (String) -> Unit, unit: String, gradientStart: Color, gradientEnd: Color, surfaceColor: Color, presets: List<String>, onPresetClick: (String) -> Unit, isDecimal: Boolean = false, isDark: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(20.dp), spotColor = gradientStart.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White), shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(gradientStart, gradientEnd))), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(value = value, onValueChange = onValueChange, keyboardOptions = KeyboardOptions(keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true, suffix = { Text(unit, style = MaterialTheme.typography.bodySmall) }, shape = RoundedCornerShape(14.dp))
            if (presets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        val selected = value == preset
                        Surface(onClick = { onPresetClick(preset) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), color = if (selected) gradientStart else surfaceColor) {
                            Text(preset, modifier = Modifier.padding(vertical = 8.dp), textAlign = TextAlign.Center, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Color.White else gradientStart)
                        }
                    }
                }
            }
        }
    }
}
