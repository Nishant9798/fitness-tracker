package com.fitness.tracker.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.ui.components.AnimatedCounter
import com.fitness.tracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterScreen(viewModel: FitnessViewModel) {
    val activity = viewModel.todayActivity
    val goals = viewModel.goals
    val reminder = viewModel.waterReminder
    val isDark = viewModel.appSettings.darkMode
    val cardBg = if (isDark) DarkCardBg else Color.White
    val progress = if (goals.dailyWaterGlasses > 0) activity.waterIntake.toFloat() / goals.dailyWaterGlasses else 0f

    // Pulse animation on tap
    var pulseState by remember { mutableStateOf(false) }
    val pulseScale by animateFloatAsState(
        targetValue = if (pulseState) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pulse",
        finishedListener = { pulseState = false }
    )

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BlueGradientStart, BlueGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg), startY = 0f, endY = 400f))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)
        ) {
            Column {
                Text("Water Intake", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Stay hydrated throughout the day", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            // Main Water Card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(24.dp), spotColor = Blue60.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.scale(pulseScale)) {
                        WaterGlassVisualization(progress = progress, modifier = Modifier.size(150.dp))
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    AnimatedCounter(targetValue = activity.waterIntake, fontSize = 48.sp, color = Blue60)
                    Text("of ${goals.dailyWaterGlasses} glasses", style = MaterialTheme.typography.bodyMedium, color = LightText)

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface)) {
                        Box(modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(Brush.horizontalGradient(listOf(BlueGradientStart, BlueGradientEnd))))
                    }

                    if (progress >= 1f) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = if (isDark) Green40.copy(alpha = 0.2f) else GreenSurface) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, null, tint = Green60, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Daily goal reached!", color = Green60, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Water Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { viewModel.addWater(1); pulseState = true },
                    modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue60),
                    shape = RoundedCornerShape(16.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Filled.WaterDrop, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("+1 Glass", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { viewModel.addWater(2); pulseState = true },
                    modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue40),
                    shape = RoundedCornerShape(16.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Icon(Icons.Filled.WaterDrop, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("+2 Glasses", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reminder Settings
            Card(
                modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Notifications, null, tint = Blue60, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Water Reminder", style = MaterialTheme.typography.titleMedium)
                                Text(if (reminder.enabled) "Every ${reminder.intervalMinutes} min" else "Disabled", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(checked = reminder.enabled, onCheckedChange = { viewModel.updateWaterReminder(reminder.copy(enabled = it)) }, colors = SwitchDefaults.colors(checkedTrackColor = Blue60, checkedThumbColor = Color.White))
                    }

                    if (reminder.enabled) {
                        Spacer(modifier = Modifier.height(16.dp))
                        @Suppress("DEPRECATION") Divider(color = if (isDark) DarkDividerColor else DividerColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Reminder Interval", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(30, 60, 90, 120).forEach { minutes ->
                                val selected = reminder.intervalMinutes == minutes
                                Surface(
                                    onClick = { viewModel.updateWaterReminder(reminder.copy(intervalMinutes = minutes)) },
                                    modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Blue60 else if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface
                                ) {
                                    Text("${minutes}m", modifier = Modifier.padding(vertical = 10.dp), textAlign = TextAlign.Center, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Color.White else Blue60)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, null, tint = LightText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Active: ${reminder.startHour}:00 - ${reminder.endHour}:00", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weekly Water History
            Text("This Week", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))
            val weekData = viewModel.weekActivities
            val days = listOf("M", "T", "W", "T", "F", "S", "S")

            Card(
                modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    weekData.forEachIndexed { index, day ->
                        val reached = day.waterIntake >= goals.dailyWaterGlasses
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(
                                    if (reached) Brush.linearGradient(listOf(BlueGradientStart, BlueGradientEnd))
                                    else Brush.linearGradient(listOf(if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface, if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface))
                                ), contentAlignment = Alignment.Center
                            ) {
                                Text("${day.waterIntake}", fontSize = 12.sp, color = if (reached) Color.White else Blue60, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(days.getOrElse(index) { "" }, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (reached) Blue60 else LightText)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun WaterGlassVisualization(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), animationSpec = tween(1200), label = "water")
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height; val padding = w * 0.15f
        val glassPath = Path().apply { moveTo(padding, h * 0.1f); lineTo(padding + w * 0.05f, h * 0.9f); lineTo(w - padding - w * 0.05f, h * 0.9f); lineTo(w - padding, h * 0.1f); close() }
        val waterTop = h * 0.9f - (h * 0.8f * animatedProgress)
        val waterPath = Path().apply {
            val leftAtTop = padding + w * 0.05f * (1f - (h * 0.9f - waterTop) / (h * 0.8f))
            val rightAtTop = w - padding - w * 0.05f * (1f - (h * 0.9f - waterTop) / (h * 0.8f))
            moveTo(leftAtTop + w * 0.03f, waterTop); lineTo(padding + w * 0.05f, h * 0.9f); lineTo(w - padding - w * 0.05f, h * 0.9f); lineTo(rightAtTop - w * 0.03f, waterTop); close()
        }
        clipPath(glassPath) { drawRect(Color(0xFFE3F2FD), Offset.Zero, Size(w, h)); drawPath(waterPath, Color(0xFF42A5F5).copy(alpha = 0.5f)) }
        val bc = Color(0xFF90CAF9)
        drawLine(bc, Offset(padding, h * 0.1f), Offset(padding + w * 0.05f, h * 0.9f), 3f)
        drawLine(bc, Offset(w - padding, h * 0.1f), Offset(w - padding - w * 0.05f, h * 0.9f), 3f)
        drawLine(bc, Offset(padding + w * 0.05f, h * 0.9f), Offset(w - padding - w * 0.05f, h * 0.9f), 3f)
        drawLine(bc, Offset(padding, h * 0.1f), Offset(w - padding, h * 0.1f), 3f)
    }
}
