package com.aurora.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.tv.material3.MaterialTheme as TvMaterialTheme
import androidx.tv.material3.darkColorScheme as tvDarkColorScheme

private val AuroraColorScheme = darkColorScheme(
    primary = Color(0xFFB8D7FF),
    onPrimary = Color(0xFF142F4B),
    primaryContainer = Color(0xFF31506E),
    onPrimaryContainer = Color(0xFFD8E9FF),
    secondary = Color(0xFFBEDDD6),
    onSecondary = Color(0xFF183630),
    secondaryContainer = Color(0xFF284D47),
    onSecondaryContainer = Color(0xFFD5F5EC),
    tertiary = Color(0xFFFFD39A),
    onTertiary = Color(0xFF402B0B),
    tertiaryContainer = Color(0xFF604117),
    onTertiaryContainer = Color(0xFFFFE1B7),
    background = Color(0xFF0B0E14),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF0B0E14),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF2A3347),
    onSurfaceVariant = Color(0xFFB4BCCB),
    surfaceContainerLowest = Color(0xFF07090D),
    surfaceContainerLow = Color(0xFF121620),
    surfaceContainer = Color(0xFF181D2A),
    surfaceContainerHigh = Color(0xFF202737),
    surfaceContainerHighest = Color(0xFF2A3347),
    outline = Color(0xFF8792A5),
    outlineVariant = Color(0xFF3A4353),
    scrim = Color(0xFF000000)
)

private val AuroraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 50.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )
)

private val AuroraShapes = Shapes(
    small = CircleShape,
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AuroraTheme(content: @Composable () -> Unit) {
    TvMaterialTheme(
        colorScheme = tvDarkColorScheme(
            primary = AuroraColorScheme.primary,
            secondary = AuroraColorScheme.secondary,
            tertiary = AuroraColorScheme.tertiary,
            background = AuroraColorScheme.background,
            surface = AuroraColorScheme.surface,
            onSurface = AuroraColorScheme.onSurface
        )
    ) {
        MaterialTheme(
            colorScheme = AuroraColorScheme,
            typography = AuroraTypography,
            shapes = AuroraShapes,
            content = content
        )
    }
}
