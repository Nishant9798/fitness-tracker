package com.fitness.tracker.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.data.UserProfile
import com.fitness.tracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: FitnessViewModel) {
    val profile = viewModel.userProfile
    val isDark = viewModel.appSettings.darkMode
    val cardBg = if (isDark) DarkCardBg else Color.White
    var name by remember { mutableStateOf(profile.name) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var weight by remember { mutableStateOf(profile.weight.toString()) }
    var height by remember { mutableStateOf(profile.height.toString()) }
    var gender by remember { mutableStateOf(profile.gender) }
    var saved by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Header with avatar
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(GreenGradientStart, GreenGradientEnd, if (isDark) DarkSurfaceBg else SurfaceBg), startY = 0f, endY = 500f))
                .padding(top = 20.dp, bottom = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Profile", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Spacer(modifier = Modifier.height(20.dp))
                Box(modifier = Modifier.size(100.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(90.dp).clip(CircleShape).background(Brush.linearGradient(listOf(GreenGradientStart, GreenGradientEnd))), contentAlignment = Alignment.Center) {
                        if (name.isNotEmpty()) Text(name.first().uppercase(), fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        else Icon(Icons.Filled.Person, null, modifier = Modifier.size(42.dp), tint = Color.White)
                    }
                }
                if (name.isNotEmpty()) { Spacer(modifier = Modifier.height(10.dp)); Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White) }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            // Dark Mode Toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (isDark) Color(0xFF5C6BC0).copy(alpha = 0.15f) else Color(0xFFE8EAF6)), contentAlignment = Alignment.Center) {
                        Icon(if (isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode, null, tint = Color(0xFF5C6BC0), modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark Mode", style = MaterialTheme.typography.titleMedium)
                        Text(if (isDark) "On" else "Off", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = isDark, onCheckedChange = { viewModel.updateSettings(viewModel.appSettings.copy(darkMode = it)) },
                        colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF5C6BC0), checkedThumbColor = Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Personal Info Card
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.06f)),
                colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Personal Information", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(value = name, onValueChange = { name = it; saved = false }, label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Outlined.Person, null, tint = Green60) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() }; saved = false }, label = { Text("Age") }, leadingIcon = { Icon(Icons.Outlined.Cake, null, tint = Green60) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = weight, onValueChange = { weight = it; saved = false }, label = { Text("Weight (kg)") }, leadingIcon = { Icon(Icons.Outlined.MonitorWeight, null, tint = Green60) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(14.dp))
                        OutlinedTextField(value = height, onValueChange = { height = it; saved = false }, label = { Text("Height (cm)") }, leadingIcon = { Icon(Icons.Outlined.Height, null, tint = Green60) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(14.dp))
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("Gender", style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male" to Icons.Outlined.Male, "Female" to Icons.Outlined.Female, "Other" to Icons.Outlined.Transgender).forEach { (g, icon) ->
                            val selected = gender == g
                            Surface(onClick = { gender = g; saved = false }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = if (selected) Green60 else if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface) {
                                Row(modifier = Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(icon, null, modifier = Modifier.size(18.dp), tint = if (selected) Color.White else Green60)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(g, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Color.White else Green60)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BMI Card
            val weightVal = weight.toFloatOrNull() ?: 0f
            val heightVal = height.toFloatOrNull() ?: 0f
            if (weightVal > 0f && heightVal > 0f) {
                val bmi = weightVal / ((heightVal / 100f) * (heightVal / 100f))
                val bmiCategory = when { bmi < 18.5f -> "Underweight"; bmi < 25f -> "Normal"; bmi < 30f -> "Overweight"; else -> "Obese" }
                val bmiColors = when { bmi < 18.5f -> listOf(BlueGradientStart, BlueGradientEnd) to (if (isDark) Blue40.copy(alpha = 0.15f) else BlueSurface); bmi < 25f -> listOf(GreenGradientStart, GreenGradientEnd) to (if (isDark) Green40.copy(alpha = 0.15f) else GreenSurface); bmi < 30f -> listOf(OrangeGradientStart, OrangeGradientEnd) to (if (isDark) Orange40.copy(alpha = 0.15f) else OrangeSurface); else -> listOf(Color(0xFFE53935), Red80) to (if (isDark) Red80.copy(alpha = 0.15f) else RedSurface) }
                Card(modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp)), colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(20.dp)) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Body Mass Index", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(String.format("%.1f", bmi), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = bmiColors.first[0])
                            Surface(shape = RoundedCornerShape(6.dp), color = bmiColors.second) {
                                Text(bmiCategory, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = bmiColors.first[0])
                            }
                        }
                        Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Brush.linearGradient(bmiColors.first)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.FavoriteBorder, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weight History Chart
            val weightHistory = viewModel.weightHistory
            if (weightHistory.size >= 2) {
                Card(modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(20.dp)), colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Weight Trend", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        val target = viewModel.goals.targetWeight
                        Text("Target: ${target}kg", style = MaterialTheme.typography.bodySmall, color = Green60)
                        Spacer(modifier = Modifier.height(12.dp))
                        WeightChart(weights = weightHistory.takeLast(10).map { it.weight }, targetWeight = target, modifier = Modifier.fillMaxWidth().height(120.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Log Weight
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBg), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Log Today's Weight", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = weightInput, onValueChange = { weightInput = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { weightInput.toFloatOrNull()?.let { viewModel.addWeightEntry(it); weightInput = "" } },
                            colors = ButtonDefaults.buttonColors(containerColor = Green60),
                            shape = RoundedCornerShape(14.dp), modifier = Modifier.height(56.dp)
                        ) { Text("Log", fontWeight = FontWeight.Bold) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.updateProfile(UserProfile(name = name, age = age.toIntOrNull() ?: 25, weight = weight.toFloatOrNull() ?: 70f, height = height.toFloatOrNull() ?: 170f, gender = gender))
                    saved = true
                },
                modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Green60),
                shape = RoundedCornerShape(16.dp), elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (saved) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = if (isDark) Green40.copy(alpha = 0.2f) else GreenSurface) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Green60, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Profile saved!", color = Green60, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun WeightChart(weights: List<Float>, targetWeight: Float, modifier: Modifier = Modifier) {
    if (weights.isEmpty()) return
    val minW = minOf(weights.min(), targetWeight) - 2f
    val maxW = maxOf(weights.max(), targetWeight) + 2f
    val range = maxW - minW

    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val stepX = w / (weights.size - 1).coerceAtLeast(1)

        // Target line
        val targetY = h - ((targetWeight - minW) / range * h)
        drawLine(Green60.copy(alpha = 0.4f), Offset(0f, targetY), Offset(w, targetY), strokeWidth = 2f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))

        // Weight line
        if (weights.size >= 2) {
            val path = Path()
            weights.forEachIndexed { i, weight ->
                val x = i * stepX; val y = h - ((weight - minW) / range * h)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, Blue60, style = Stroke(width = 3f, cap = StrokeCap.Round))

            // Dots
            weights.forEachIndexed { i, weight ->
                val x = i * stepX; val y = h - ((weight - minW) / range * h)
                drawCircle(Color.White, radius = 5f, center = Offset(x, y))
                drawCircle(Blue60, radius = 4f, center = Offset(x, y))
            }
        }
    }
}
