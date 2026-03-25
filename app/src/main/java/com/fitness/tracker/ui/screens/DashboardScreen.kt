package com.fitness.tracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.data.MotivationalQuotes
import com.fitness.tracker.ui.components.AnimatedCounter
import com.fitness.tracker.ui.components.StreakBadge
import com.fitness.tracker.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(viewModel: FitnessViewModel) {
    val activity = viewModel.todayActivity
    val goals = viewModel.goals
    val profile = viewModel.userProfile
    val isDark = viewModel.appSettings.darkMode
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
    val quote = remember { MotivationalQuotes.getTodayQuote() }
    val cardBg = if (isDark) DarkCardBg else Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GreenGradientStart, GreenGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg),
                        startY = 0f, endY = 500f
                    )
                )
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(today, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (profile.name.isNotEmpty()) "Hello, ${profile.name}!" else "Hello there!",
                            style = MaterialTheme.typography.headlineLarge, color = Color.White
                        )
                    }
                    // Streak badge
                    StreakBadge(streakDays = viewModel.streak)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Let's crush your goals today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Motivational Quote Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg2 else GoldLight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("💡", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "\"${quote.first}\"",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark) DarkDarkText else DarkText,
                            lineHeight = 18.sp
                        )
                        Text(
                            "— ${quote.second}",
                            fontSize = 11.sp,
                            color = if (isDark) DarkLightText else LightText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Progress Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Green60.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val overallProgress = calculateOverallProgress(
                        activity.steps, goals.dailySteps,
                        activity.caloriesBurned, goals.dailyCalories,
                        activity.waterIntake, goals.dailyWaterGlasses
                    )
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressRing(progress = overallProgress, modifier = Modifier.size(170.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedCounter(
                                targetValue = (overallProgress * 100).toInt(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Green40
                            )
                            Text("% Daily Goal", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stats Cards Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f), icon = Icons.Outlined.DirectionsWalk,
                    title = "Steps", value = activity.steps, target = "/ ${formatNumber(goals.dailySteps)}",
                    progress = activity.steps.toFloat() / goals.dailySteps,
                    gradientStart = GreenGradientStart, gradientEnd = GreenGradientEnd,
                    surfaceColor = if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface, isDark = isDark
                )
                StatCard(
                    modifier = Modifier.weight(1f), icon = Icons.Outlined.LocalFireDepartment,
                    title = "Calories", value = activity.caloriesBurned, target = "/ ${goals.dailyCalories} kcal",
                    progress = activity.caloriesBurned.toFloat() / goals.dailyCalories,
                    gradientStart = OrangeGradientStart, gradientEnd = OrangeGradientEnd,
                    surfaceColor = if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface, isDark = isDark
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f), icon = Icons.Outlined.FitnessCenter,
                    title = "Workouts", value = activity.workouts.size, target = "today",
                    progress = if (goals.weeklyWorkouts > 0) viewModel.getWeeklyWorkoutCount().toFloat() / goals.weeklyWorkouts else 0f,
                    gradientStart = PurpleGradientStart, gradientEnd = PurpleGradientEnd,
                    surfaceColor = if (isDark) Purple60.copy(alpha = 0.15f) else PurpleSurface, isDark = isDark
                )
                StatCard(
                    modifier = Modifier.weight(1f), icon = Icons.Outlined.WaterDrop,
                    title = "Water", value = activity.waterIntake, target = "/ ${goals.dailyWaterGlasses} glasses",
                    progress = activity.waterIntake.toFloat() / goals.dailyWaterGlasses,
                    gradientStart = BlueGradientStart, gradientEnd = BlueGradientEnd,
                    surfaceColor = if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface, isDark = isDark
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sleep & Heart Rate Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStatCard(
                    Modifier.weight(1f), "Sleep", "${activity.sleepHours}h",
                    "/ ${goals.dailySleepHours}h", Icons.Outlined.Bedtime,
                    Color(0xFF5C6BC0), if (isDark) Color(0xFF5C6BC0).copy(alpha = 0.15f) else Color(0xFFE8EAF6),
                    isDark
                )
                MiniStatCard(
                    Modifier.weight(1f), "Heart Rate",
                    if (activity.heartRate > 0) "${activity.heartRate}" else "--",
                    "bpm", Icons.Outlined.MonitorHeart,
                    Red80, if (isDark) Red80.copy(alpha = 0.15f) else RedSurface, isDark
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weekly Activity Chart
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Weekly Steps", style = MaterialTheme.typography.titleMedium)
                Text("${formatNumber(viewModel.weekActivities.sumOf { it.steps })} total", style = MaterialTheme.typography.bodySmall, color = Green60)
            }
            Spacer(modifier = Modifier.height(10.dp))
            WeeklyChart(viewModel.weekActivities.map { it.steps }, goals.dailySteps, isDark)

            Spacer(modifier = Modifier.height(24.dp))

            // Today's Workouts
            if (activity.workouts.isNotEmpty()) {
                Text("Today's Workouts", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                activity.workouts.forEach { workout ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(PurpleGradientStart, PurpleGradientEnd))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.FitnessCenter, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(workout.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${workout.durationMinutes} min  ·  ${workout.caloriesBurned} kcal", style = MaterialTheme.typography.bodySmall)
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = if (isDark) Purple60.copy(alpha = 0.2f) else PurpleSurface) {
                                Text(workout.type, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, color = Purple60, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun MiniStatCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    surfaceColor: Color,
    isDark: Boolean
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(surfaceColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 1.dp))
                }
            }
        }
    }
}

@Composable
fun CircularProgressRing(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(1200), label = "progress"
    )
    Canvas(modifier = modifier) {
        val strokeWidth = 14.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val topLeft = Offset((size.width - radius * 2) / 2, (size.height - radius * 2) / 2)
        drawArc(Color(0xFFE8E8E8), -90f, 360f, false, topLeft, Size(radius * 2, radius * 2), style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawArc(
            brush = Brush.sweepGradient(0f to Color(0xFF43A047), 0.5f to Color(0xFF66BB6A), 1f to Color(0xFF43A047)),
            startAngle = -90f, sweepAngle = 360f * animatedProgress, useCenter = false,
            topLeft = topLeft, size = Size(radius * 2, radius * 2), style = Stroke(strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier, icon: ImageVector, title: String, value: Int, target: String,
    progress: Float, gradientStart: Color, gradientEnd: Color, surfaceColor: Color, isDark: Boolean
) {
    Card(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(20.dp), spotColor = gradientStart.copy(alpha = 0.12f)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(surfaceColor), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = gradientStart, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                AnimatedCounter(targetValue = value, fontSize = 26.sp, formatNumber = true)
                Spacer(modifier = Modifier.width(4.dp))
                Text(target, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 3.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(surfaceColor)) {
                Box(modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(gradientStart, gradientEnd))))
            }
        }
    }
}

@Composable
fun WeeklyChart(stepsPerDay: List<Int>, goal: Int, isDark: Boolean) {
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val maxSteps = maxOf(stepsPerDay.maxOrNull() ?: 1, goal)
    Card(
        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        colors = CardDefaults.cardColors(containerColor = if (isDark) DarkCardBg else Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                stepsPerDay.forEachIndexed { index, steps ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        val height = if (maxSteps > 0) (steps.toFloat() / maxSteps * 80).coerceAtLeast(6f) else 6f
                        val reachedGoal = steps >= goal
                        if (steps > 0) {
                            Text(formatCompact(steps), fontSize = 8.sp, color = if (reachedGoal) Green60 else LightText, fontWeight = if (reachedGoal) FontWeight.Bold else FontWeight.Normal)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Box(modifier = Modifier.width(24.dp).height(height.dp).clip(RoundedCornerShape(6.dp)).background(
                            if (reachedGoal) Brush.verticalGradient(listOf(GreenGradientStart, GreenGradientEnd))
                            else Brush.verticalGradient(listOf(Green60.copy(alpha = 0.25f), Green60.copy(alpha = 0.15f)))
                        ))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(days.getOrElse(index) { "" }, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (reachedGoal) Green60 else LightText)
                    }
                }
            }
        }
    }
}

private fun calculateOverallProgress(steps: Int, stepsGoal: Int, calories: Int, caloriesGoal: Int, water: Int, waterGoal: Int): Float {
    val s = if (stepsGoal > 0) (steps.toFloat() / stepsGoal).coerceAtMost(1f) else 0f
    val c = if (caloriesGoal > 0) (calories.toFloat() / caloriesGoal).coerceAtMost(1f) else 0f
    val w = if (waterGoal > 0) (water.toFloat() / waterGoal).coerceAtMost(1f) else 0f
    return (s + c + w) / 3f
}

fun formatNumber(n: Int): String = if (n >= 1000) String.format("%,d", n) else n.toString()
fun formatCompact(n: Int): String = if (n >= 1000) "${n / 1000}k" else n.toString()
