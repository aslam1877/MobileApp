package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Material 3 dark color scheme wired to App's Carbon + Safety Orange palette.
// Notice how we intentionally avoid dynamic colors so the restaurant branding
// always stays consistent on every Android device.
private val AppDarkColorScheme = darkColorScheme(
    primary = SafetyOrange,
    onPrimary = CarbonBackground,
    primaryContainer = SafetyOrangeContainer,
    onPrimaryContainer = SafetyOrange,
    secondary = AcidLime,
    onSecondary = CarbonBackground,
    secondaryContainer = AcidLimeContainer,
    onSecondaryContainer = AcidLime,
    tertiary = AcidLime,
    onTertiary = CarbonBackground,
    background = CarbonBackground,
    onBackground = ChalkText,
    surface = CarbonBackground,
    onSurface = ChalkText,
    surfaceVariant = CardCharcoal,
    onSurfaceVariant = MutedAsh,
    surfaceContainerLowest = CarbonBackground,
    surfaceContainerLow = CardCharcoal,
    surfaceContainer = CardCharcoal,
    surfaceContainerHigh = ElevatedSlate,
    surfaceContainerHighest = ElevatedSlate,
    outline = SubtleDivider,
    outlineVariant = SubtleDivider,
    error = ChiliRed,
    onError = ChalkText,
    errorContainer = ChiliRedContainer,
    onErrorContainer = ChiliRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
