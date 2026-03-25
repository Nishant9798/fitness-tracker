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
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.ui.components.AnimatedCounter
import com.fitness.tracker.ui.theme.*

@Composable
fun ActivityScreen(viewModel: FitnessViewModel) {
    val activity = viewModel.todayActivity
    val goals = viewModel.goals
    val isDark = viewModel.appSettings.darkMode
    val cardBg = if (isDark) DarkCardBg else Color.White
    var stepsToAdd by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(GreenGradientStart, GreenGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg), startY = 0f, endY = 400f))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Text("Daily Activity", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Track your steps and calories", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Auto Step Tracking Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (viewModel.stepCounterRunning) Brush.linearGradient(listOf(GreenGradientStart, GreenGradientEnd)) else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (viewModel.stepCounterRunning) Icons.Filled.DirectionsWalk else Icons.Outlined.DirectionsWalk,
                            null, tint = Color.White, modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Auto Step Tracking",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (!viewModel.stepCounterAvailable) "Sensor not available on this device"
                            else if (viewModel.stepCounterRunning) "Counting your steps automatically"
                            else "Tap to start tracking",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = viewModel.stepCounterRunning,
                        onCheckedChange = {
                            if (it) viewModel.startStepCounter()
                            else viewModel.stopStepCounter()
                        },
                        enabled = viewModel.stepCounterAvailable,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Green60,
                            checkedThumbColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Steps Card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Green60.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(GreenGradientStart, GreenGradientEnd))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.DirectionsWalk, null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Steps Today", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedCounter(targetValue = activity.steps, fontSize = 20.sp, formatNumber = true, color = if (isDark) DarkDarkText else DarkText)
                                Text(" / ${formatNumber(goals.dailySteps)}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 2.dp))
                            }
                        }
                        val pct = ((activity.steps.toFloat() / goals.dailySteps) * 100).toInt().coerceAtMost(100)
                        Surface(shape = RoundedCornerShape(8.dp), color = if (isDark) Green40.copy(alpha = 0.2f) else GreenSurface) {
                            Text("$pct%", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Green60)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface)) {
                        Box(modifier = Modifier.fillMaxWidth((activity.steps.toFloat() / goals.dailySteps).coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(Brush.horizontalGradient(listOf(GreenGradientStart, GreenGradientEnd))))
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = stepsToAdd, onValueChange = { stepsToAdd = it.filter { c -> c.isDigit() } },
                            label = { Text("Add Steps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { stepsToAdd.toIntOrNull()?.let { viewModel.addSteps(it); stepsToAdd = "" } },
                            colors = ButtonDefaults.buttonColors(containerColor = Green60),
                            shape = RoundedCornerShape(14.dp), modifier = Modifier.height(56.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Icon(Icons.Filled.Add, "Add", Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(500 to "500", 1000 to "1K", 2000 to "2K", 5000 to "5K").forEach { (steps, label) ->
                            Surface(
                                onClick = { viewModel.addSteps(steps) }, modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface
                            ) {
                                Text("+$label", modifier = Modifier.padding(vertical = 10.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Green60, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Calories Card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Orange60.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(OrangeGradientStart, OrangeGradientEnd))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.LocalFireDepartment, null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Calories Burned", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.Bottom) {
                                AnimatedCounter(targetValue = activity.caloriesBurned, fontSize = 20.sp, color = if (isDark) DarkDarkText else DarkText)
                                Text(" / ${goals.dailyCalories} kcal", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 2.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface)) {
                        Box(modifier = Modifier.fillMaxWidth((activity.caloriesBurned.toFloat() / goals.dailyCalories).coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(Brush.horizontalGradient(listOf(OrangeGradientStart, OrangeGradientEnd))))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CalorieBreakdownItem(Icons.Outlined.DirectionsWalk, "From Steps", "~${(activity.steps * 0.04).toInt()} kcal", Green60)
                        CalorieBreakdownItem(Icons.Outlined.FitnessCenter, "From Workouts", "${activity.workouts.sumOf { it.caloriesBurned }} kcal", Purple60)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sleep & Heart Rate Input
            Text("Health Metrics", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HealthInputCard(Modifier.weight(1f), "Sleep", "${activity.sleepHours}", "hours", Icons.Outlined.Bedtime, Color(0xFF5C6BC0), isDark) { value ->
                    value.toFloatOrNull()?.let { viewModel.updateSleep(it) }
                }
                HealthInputCard(Modifier.weight(1f), "Heart Rate", "${activity.heartRate}", "bpm", Icons.Outlined.MonitorHeart, Red80, isDark) { value ->
                    value.toIntOrNull()?.let { viewModel.updateHeartRate(it) }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Weekly Overview
            Text("This Week", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            val weekData = viewModel.weekActivities
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WeekSummaryItem(Modifier.weight(1f), "Steps", formatNumber(weekData.sumOf { it.steps }), Icons.Outlined.DirectionsWalk, GreenGradientStart, if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface, isDark)
                WeekSummaryItem(Modifier.weight(1f), "Calories", formatNumber(weekData.sumOf { it.caloriesBurned }), Icons.Outlined.LocalFireDepartment, OrangeGradientStart, if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface, isDark)
                WeekSummaryItem(Modifier.weight(1f), "Workouts", "${weekData.sumOf { it.workouts.size }}", Icons.Outlined.FitnessCenter, PurpleGradientStart, if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface, isDark)
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthInputCard(modifier: Modifier, title: String, currentValue: String, unit: String, icon: ImageVector, color: Color, isDark: Boolean, onSave: (String) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf(currentValue) }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { editing = !editing; inputValue = currentValue }
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = if (isDark) 0.2f else 0.1f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.bodySmall)
            if (editing) {
                OutlinedTextField(
                    value = inputValue, onValueChange = { inputValue = it },
                    modifier = Modifier.fillMaxWidth().height(48.dp), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = { onSave(inputValue); editing = false },
                    shape = RoundedCornerShape(8.dp), color = color
                ) {
                    Text("Save", modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(currentValue, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
                Text(unit, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun CalorieBreakdownItem(icon: ImageVector, label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = DarkText)
        }
    }
}

@Composable
fun WeekSummaryItem(modifier: Modifier, label: String, value: String, icon: ImageVector, color: Color, surfaceColor: Color, isDark: Boolean) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(surfaceColor), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isDark) DarkDarkText else DarkText)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
