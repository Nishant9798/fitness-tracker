package com.fitness.tracker.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.data.Workout
import com.fitness.tracker.ui.components.AnimatedCounter
import com.fitness.tracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(viewModel: FitnessViewModel) {
    val activity = viewModel.todayActivity
    val isDark = viewModel.appSettings.darkMode
    val cardBg = if (isDark) DarkCardBg else Color.White
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PurpleGradientStart, PurpleGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg), startY = 0f, endY = 400f))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Workouts", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Log and track your exercises", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                }
                FloatingActionButton(
                    onClick = { showAddDialog = true }, containerColor = Color.White, contentColor = Purple60,
                    modifier = Modifier.size(48.dp), shape = RoundedCornerShape(14.dp),
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) { Icon(Icons.Filled.Add, contentDescription = "Add Workout") }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Summary Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WorkoutSummaryCard(Modifier.weight(1f), activity.workouts.size, "Today", Icons.Outlined.EventNote, PurpleGradientStart, PurpleGradientEnd, isDark)
                WorkoutSummaryCard(Modifier.weight(1f), activity.workouts.sumOf { it.durationMinutes }, "Minutes", Icons.Outlined.Timer, OrangeGradientStart, OrangeGradientEnd, isDark)
                WorkoutSummaryCard(Modifier.weight(1f), activity.workouts.sumOf { it.caloriesBurned }, "Calories", Icons.Outlined.LocalFireDepartment, Color(0xFFE53935), Red80, isDark)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (activity.workouts.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.FitnessCenter, null, modifier = Modifier.size(36.dp), tint = Purple60)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No workouts yet today", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Tap + or use a quick template below", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            } else {
                Text("Today's Workouts", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))

                activity.workouts.forEach { workout ->
                    // Swipe to delete
                    val dismissState = rememberDismissState(
                        confirmValueChange = {
                            if (it == DismissValue.DismissedToStart) {
                                viewModel.removeWorkout(workout.id)
                                true
                            } else false
                        }
                    )
                    SwipeToDismiss(
                        state = dismissState,
                        directions = setOf(DismissDirection.EndToStart),
                        background = {
                            val color by animateColorAsState(
                                if (dismissState.targetValue == DismissValue.DismissedToStart) Red80 else Color.Transparent,
                                label = "swipeBg"
                            )
                            Box(
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)).background(color).padding(end = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(Icons.Filled.Delete, "Delete", tint = Color.White)
                            }
                        },
                        dismissContent = {
                            WorkoutCard(workout, isDark) { viewModel.removeWorkout(workout.id) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Quick Add", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))

            val templates = listOf(
                Triple("Morning Run", "Cardio", 30) to Icons.Outlined.DirectionsRun,
                Triple("Weight Training", "Strength", 45) to Icons.Outlined.FitnessCenter,
                Triple("Yoga Session", "Flexibility", 30) to Icons.Outlined.SelfImprovement,
                Triple("HIIT Workout", "Cardio", 20) to Icons.Outlined.Bolt,
                Triple("Swimming", "Cardio", 40) to Icons.Outlined.Pool,
                Triple("Cycling", "Cardio", 35) to Icons.Outlined.DirectionsBike,
            )

            templates.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (data, icon) ->
                        val (name, type, duration) = data
                        Card(
                            onClick = {
                                viewModel.addWorkout(Workout(name = name, type = type, durationMinutes = duration, caloriesBurned = when (type) { "Cardio" -> duration * 10; "Strength" -> duration * 8; else -> duration * 5 }))
                            },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface), contentAlignment = Alignment.Center) {
                                    Icon(icon, null, tint = Purple60, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("$type · ${duration}min", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(90.dp))
        }
    }

    if (showAddDialog) {
        AddWorkoutDialog(onDismiss = { showAddDialog = false }, onAdd = { viewModel.addWorkout(it); showAddDialog = false }, isDark = isDark)
    }
}

@Composable
fun WorkoutSummaryCard(modifier: Modifier, value: Int, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, gradientStart: Color, gradientEnd: Color, isDark: Boolean) {
    Card(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(18.dp), spotColor = gradientStart.copy(alpha = 0.15f)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White), shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Brush.linearGradient(listOf(gradientStart, gradientEnd))), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedCounter(targetValue = value, fontSize = 24.sp, color = if (isDark) DarkDarkText else DarkText)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun WorkoutCard(workout: Workout, isDark: Boolean, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(18.dp), spotColor = Purple60.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White), shape = RoundedCornerShape(18.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(PurpleGradientStart, PurpleGradientEnd))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (workout.type) { "Cardio" -> Icons.Filled.DirectionsRun; "Strength" -> Icons.Filled.FitnessCenter; "Flexibility" -> Icons.Filled.SelfImprovement; else -> Icons.Filled.SportsGymnastics },
                    null, tint = Color.White, modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Timer, null, Modifier.size(12.dp), tint = LightText)
                    Text(" ${workout.durationMinutes} min", style = MaterialTheme.typography.bodySmall)
                    Text("  ·  ", style = MaterialTheme.typography.bodySmall)
                    Icon(Icons.Outlined.LocalFireDepartment, null, Modifier.size(12.dp), tint = Orange60)
                    Text(" ${workout.caloriesBurned} kcal", style = MaterialTheme.typography.bodySmall.copy(color = Orange60))
                }
                if (workout.notes.isNotEmpty()) Text(workout.notes, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(shape = RoundedCornerShape(8.dp), color = if (isDark) Purple60.copy(alpha = 0.2f) else PurpleSurface) {
                    Text(workout.type, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 10.sp, color = Purple60, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("← swipe to delete", fontSize = 9.sp, color = LightText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWorkoutDialog(onDismiss: () -> Unit, onAdd: (Workout) -> Unit, isDark: Boolean) {
    var name by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Cardio") }
    val types = listOf("Cardio", "Strength", "Flexibility", "Sports", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(listOf(PurpleGradientStart, PurpleGradientEnd))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Add Workout", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Workout Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.forEach { type ->
                        FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type, fontSize = 11.sp) }, modifier = Modifier.height(32.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = duration, onValueChange = { duration = it.filter { c -> c.isDigit() } }, label = { Text("Minutes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = calories, onValueChange = { calories = it.filter { c -> c.isDigit() } }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp))
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth(), maxLines = 2, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onAdd(Workout(name = name, type = selectedType, durationMinutes = duration.toIntOrNull() ?: 0, caloriesBurned = calories.toIntOrNull() ?: 0, notes = notes)) }, colors = ButtonDefaults.buttonColors(containerColor = Purple60), shape = RoundedCornerShape(12.dp)) { Text("Add Workout", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        shape = RoundedCornerShape(24.dp)
    )
}
