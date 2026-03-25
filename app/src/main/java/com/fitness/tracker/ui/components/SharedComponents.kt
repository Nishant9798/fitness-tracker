package com.fitness.tracker.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitness.tracker.ui.theme.*
import kotlin.math.sin
import kotlin.random.Random

// Animated counting number
@Composable
fun AnimatedCounter(
    targetValue: Int,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    color: Color = DarkText,
    formatNumber: Boolean = false
) {
    var previousValue by remember { mutableStateOf(0) }
    val animatedValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "counter"
    )

    LaunchedEffect(targetValue) {
        previousValue = targetValue
    }

    val displayText = if (formatNumber && animatedValue >= 1000) {
        String.format("%,d", animatedValue)
    } else {
        animatedValue.toString()
    }

    Text(
        text = displayText,
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color
    )
}

@Composable
fun AnimatedFloatCounter(
    targetValue: Float,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 26.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    color: Color = DarkText,
    decimals: Int = 1
) {
    val animatedValue by animateFloatAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "floatCounter"
    )

    Text(
        text = String.format("%.${decimals}f", animatedValue),
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color
    )
}

// Confetti celebration overlay
@Composable
fun ConfettiOverlay(
    isVisible: Boolean,
    onDismiss: () -> Unit
) {
    if (!isVisible) return

    val particles = remember {
        (0..40).map {
            ConfettiParticle(
                x = Random.nextFloat(),
                speed = 0.002f + Random.nextFloat() * 0.004f,
                amplitude = 20f + Random.nextFloat() * 30f,
                color = listOf(
                    Green60, Blue60, Orange60, Purple60, Red80,
                    GoldColor, Green80, Blue80
                ).random(),
                size = 6f + Random.nextFloat() * 8f,
                phase = Random.nextFloat() * 6.28f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    // Auto dismiss after animation
    LaunchedEffect(isVisible) {
        if (isVisible) {
            kotlinx.coroutines.delay(3000)
            onDismiss()
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val y = progress * size.height * 1.2f * (particle.speed / 0.004f)
            val x = particle.x * size.width +
                    sin((progress * 10f + particle.phase).toDouble()).toFloat() * particle.amplitude
            if (y < size.height) {
                drawCircle(
                    color = particle.color.copy(alpha = (1f - progress).coerceIn(0f, 1f)),
                    radius = particle.size,
                    center = Offset(x, y)
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val speed: Float,
    val amplitude: Float,
    val color: Color,
    val size: Float,
    val phase: Float
)

// Goal completion celebration card
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun GoalCelebrationBanner(
    title: String,
    message: String,
    onDismiss: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "celebScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = GoldLight),
        shape = RoundedCornerShape(16.dp),
        onClick = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Orange60
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                fontSize = 13.sp,
                color = MediumText,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Streak badge
@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    if (streakDays <= 0) return

    val infiniteTransition = rememberInfiniteTransition(label = "flame")
    val flameScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameScale"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = OrangeSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flame emoji via text with animated feel
            Text(
                text = "🔥",
                fontSize = (16 * flameScale).sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$streakDays day streak",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Orange60
            )
        }
    }
}

// Pulse animation for water drop
@Composable
fun PulseEffect(
    trigger: Boolean,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (trigger) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size((100 * scale).dp)) {
            content()
        }
    }
}
