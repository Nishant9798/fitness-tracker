package com.fitness.tracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.tracker.data.FitnessViewModel
import com.fitness.tracker.data.GoalCompletion
import com.fitness.tracker.data.UndoAction
import com.fitness.tracker.ui.components.ConfettiOverlay
import com.fitness.tracker.ui.screens.*
import com.fitness.tracker.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: FitnessViewModel = viewModel()
            val isDark = viewModel.appSettings.darkMode

            FitnessTrackerTheme(darkTheme = isDark) {
                val showOnboarding = !viewModel.appSettings.onboardingComplete
                if (showOnboarding) {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onComplete = { }
                    )
                } else {
                    // Request permissions and start step counter
                    RequestPermissionsAndStartSteps(viewModel)
                    FitnessApp(viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when coming back to app
        val viewModel = androidx.lifecycle.ViewModelProvider(this)[FitnessViewModel::class.java]
        viewModel.refreshToday()
    }
}

@Composable
fun RequestPermissionsAndStartSteps(viewModel: FitnessViewModel) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
            } else {
                true // No runtime permission needed below Android 10
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val activityRecognition = permissions[Manifest.permission.ACTIVITY_RECOGNITION] ?: true
        val notifications = permissions[Manifest.permission.POST_NOTIFICATIONS] ?: true
        permissionGranted = activityRecognition
        if (activityRecognition && viewModel.stepCounterAvailable) {
            viewModel.startStepCounter()
        }
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else if (viewModel.stepCounterAvailable && !viewModel.stepCounterRunning) {
            viewModel.startStepCounter()
        }
    }
}

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : Screen("dashboard", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Activity : Screen("activity", "Activity", Icons.Filled.DirectionsWalk, Icons.Outlined.DirectionsWalk)
    object Workout : Screen("workout", "Workout", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter)
    object Water : Screen("water", "Water", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop)
    object Goals : Screen("goals", "Goals", Icons.Filled.Flag, Icons.Outlined.Flag)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessApp(viewModel: FitnessViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var showConfetti by remember { mutableStateOf(false) }
    var celebrationMessage by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = viewModel.appSettings.darkMode
    val navBg = if (isDark) DarkCardBg else Color.White

    val screens = listOf(
        Screen.Dashboard, Screen.Activity, Screen.Workout,
        Screen.Water, Screen.Goals, Screen.Profile
    )

    // Watch for goal completions
    LaunchedEffect(viewModel.todayActivity) {
        val goal = viewModel.checkGoalCompleted()
        if (goal != null) {
            showConfetti = true
            celebrationMessage = when (goal) {
                GoalCompletion.STEPS -> "Steps goal reached!"
                GoalCompletion.WATER -> "Water goal reached!"
                GoalCompletion.CALORIES -> "Calories goal reached!"
            }
        }
    }

    // Snackbar undo for actions
    LaunchedEffect(viewModel.lastAction) {
        val action = viewModel.lastAction ?: return@LaunchedEffect
        val message = when (action) {
            is UndoAction.StepsAdded -> "Added ${action.steps} steps"
            is UndoAction.WaterAdded -> "Added ${action.glasses} glass${if (action.glasses > 1) "es" else ""}"
            is UndoAction.WorkoutAdded -> "Workout added"
        }
        val result = snackbarHostState.showSnackbar(
            message = message, actionLabel = "Undo", duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.undoLastAction()
        else viewModel.clearLastAction()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = if (isDark) DarkSurfaceBg else SurfaceBg,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data, shape = RoundedCornerShape(14.dp),
                        containerColor = if (isDark) DarkCardBg2 else DarkText,
                        contentColor = Color.White, actionColor = Green80,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .shadow(20.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), spotColor = Color.Black.copy(alpha = 0.08f))
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    color = navBg, tonalElevation = 0.dp
                ) {
                    NavigationBar(containerColor = navBg, tonalElevation = 0.dp, modifier = Modifier.height(72.dp)) {
                        screens.forEach { screen ->
                            val selected = currentScreen.route == screen.route
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        if (selected) screen.selectedIcon else screen.unselectedIcon,
                                        contentDescription = screen.title,
                                        modifier = Modifier.size(if (selected) 26.dp else 24.dp)
                                    )
                                },
                                label = { Text(screen.title, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1) },
                                selected = selected,
                                onClick = { currentScreen = screen },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Green60, selectedTextColor = Green60,
                                    indicatorColor = if (isDark) Green40.copy(alpha = 0.2f) else GreenSurface,
                                    unselectedIconColor = if (isDark) DarkLightText else LightText,
                                    unselectedTextColor = if (isDark) DarkLightText else LightText
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        Screen.Dashboard -> DashboardScreen(viewModel)
                        Screen.Activity -> ActivityScreen(viewModel)
                        Screen.Workout -> WorkoutScreen(viewModel)
                        Screen.Water -> WaterScreen(viewModel)
                        Screen.Goals -> GoalsScreen(viewModel)
                        Screen.Profile -> ProfileScreen(viewModel)
                    }
                }
            }
        }

        if (showConfetti) {
            ConfettiOverlay(isVisible = true, onDismiss = { showConfetti = false })
        }
    }
}
