package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val labelVi: String) {
    LIGHT("Sáng"),
    DARK("Tối")
}

private val LightColors = lightColorScheme(
    primary = BrassGoldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6E3BA),
    onPrimaryContainer = Color(0xFF2D1E00),
    secondary = RangefinderRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD4),
    onSecondaryContainer = Color(0xFF410002),
    tertiary = OpticalMint,
    onTertiary = Color(0xFF00210E),
    background = LightIvoryBg,
    onBackground = LightInkText,
    surface = LightIvorySurface,
    onSurface = LightInkText,
    surfaceVariant = LightIvorySurfaceVariant,
    onSurfaceVariant = LightMutedText,
    outline = LightIvoryOutline,
    outlineVariant = Color(0xFFE3DACB)
)

private val TrueDarkOledColors = darkColorScheme(
    primary = BrassGoldBright,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF3A2906),
    onPrimaryContainer = Color(0xFFFFE8B8),
    secondary = RangefinderRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4E120D),
    onSecondaryContainer = Color(0xFFFFDAD4),
    tertiary = OpticalMint,
    onTertiary = Color(0xFF00391A),
    background = OledBlackBg,
    onBackground = DarkIvoryText,
    surface = OledSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = OledSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = OledOutline,
    outlineVariant = Color(0xFF1F1D1A)
)

val FiftyMmShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FiftyMmTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.DARK -> TrueDarkOledColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FiftyMmTypography,
        shapes = FiftyMmShapes,
        content = content
    )
}
