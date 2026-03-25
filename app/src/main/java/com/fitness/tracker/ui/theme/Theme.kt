package com.fitness.tracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Primary Greens
val Green80 = Color(0xFF66BB6A)
val Green60 = Color(0xFF43A047)
val Green40 = Color(0xFF2E7D32)
val GreenDark = Color(0xFF1B5E20)
val GreenLight = Color(0xFFC8E6C9)
val GreenSurface = Color(0xFFE8F5E9)

// Blues (Water)
val Blue80 = Color(0xFF42A5F5)
val Blue60 = Color(0xFF1E88E5)
val Blue40 = Color(0xFF1565C0)
val BlueSurface = Color(0xFFE3F2FD)

// Orange (Calories)
val Orange80 = Color(0xFFFF9800)
val Orange60 = Color(0xFFF57C00)
val Orange40 = Color(0xFFE65100)
val OrangeSurface = Color(0xFFFFF3E0)

// Red
val Red80 = Color(0xFFEF5350)
val RedSurface = Color(0xFFFFEBEE)

// Purple (Workouts)
val Purple80 = Color(0xFFAB47BC)
val Purple60 = Color(0xFF8E24AA)
val PurpleSurface = Color(0xFFF3E5F5)

// Neutrals - Light
val CardBg = Color(0xFFFFFFFF)
val SurfaceBg = Color(0xFFF8FAF8)
val DarkText = Color(0xFF1A1C1E)
val MediumText = Color(0xFF49454F)
val LightText = Color(0xFF79747E)
val DividerColor = Color(0xFFE8E8E8)

// Neutrals - Dark
val DarkSurfaceBg = Color(0xFF121212)
val DarkCardBg = Color(0xFF1E1E1E)
val DarkCardBg2 = Color(0xFF2C2C2C)
val DarkDarkText = Color(0xFFE6E1E5)
val DarkMediumText = Color(0xFFCAC4D0)
val DarkLightText = Color(0xFF938F99)
val DarkDividerColor = Color(0xFF3C3C3C)

// Gradients
val GreenGradientStart = Color(0xFF43A047)
val GreenGradientEnd = Color(0xFF66BB6A)
val BlueGradientStart = Color(0xFF1E88E5)
val BlueGradientEnd = Color(0xFF42A5F5)
val OrangeGradientStart = Color(0xFFF57C00)
val OrangeGradientEnd = Color(0xFFFFB74D)
val PurpleGradientStart = Color(0xFF8E24AA)
val PurpleGradientEnd = Color(0xFFCE93D8)

// Celebration
val GoldColor = Color(0xFFFFD700)
val GoldLight = Color(0xFFFFF8E1)

private val LightColorScheme = lightColorScheme(
    primary = Green60,
    onPrimary = Color.White,
    primaryContainer = GreenLight,
    onPrimaryContainer = GreenDark,
    secondary = Blue60,
    onSecondary = Color.White,
    secondaryContainer = BlueSurface,
    onSecondaryContainer = Blue40,
    tertiary = Orange60,
    onTertiary = Color.White,
    background = SurfaceBg,
    surface = Color.White,
    surfaceVariant = Color(0xFFF0F0F0),
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = MediumText,
    outline = Color(0xFFCAC4D0),
    outlineVariant = DividerColor,
)

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = GreenDark,
    primaryContainer = Green40,
    onPrimaryContainer = GreenLight,
    secondary = Blue80,
    onSecondary = Blue40,
    secondaryContainer = Blue40,
    onSecondaryContainer = BlueSurface,
    tertiary = Orange80,
    onTertiary = Orange40,
    background = DarkSurfaceBg,
    surface = DarkCardBg,
    surfaceVariant = DarkCardBg2,
    onBackground = DarkDarkText,
    onSurface = DarkDarkText,
    onSurfaceVariant = DarkMediumText,
    outline = Color(0xFF5C5C5C),
    outlineVariant = DarkDividerColor,
)

val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp
    ),
)

@Composable
fun FitnessTrackerTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
