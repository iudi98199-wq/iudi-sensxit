package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.model.AppPreferences

data class SensixExtras(
    val glowColor: Color = NeonPurpleDark,
    val accentSecondary: Color = NeonMagenta,
    val glowIntensity: Float = 0.75f,
    val animationsEnabled: Boolean = true,
    val compactUi: Boolean = false
)

val LocalSensixExtras = staticCompositionLocalOf { SensixExtras() }

private val SensixShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IudiSensixTheme(
    preferences: AppPreferences = AppPreferences(),
    content: @Composable () -> Unit
) {
    val primary = Color(preferences.palette.primaryHex)
    val secondary = Color(preferences.palette.secondaryHex)
    val glow = Color(preferences.palette.glowHex)

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF0A0318),
        primaryContainer = glow.copy(alpha = 0.25f),
        onPrimaryContainer = TextPrimary,
        secondary = secondary,
        onSecondary = Color(0xFF0A0318),
        secondaryContainer = secondary.copy(alpha = 0.18f),
        onSecondaryContainer = TextPrimary,
        tertiary = NeonCyan,
        background = VoidBlack,
        onBackground = TextPrimary,
        surface = DeepSurface,
        onSurface = TextPrimary,
        surfaceVariant = CardSurface,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = VoidBlack,
        surfaceContainerLow = DeepSurface,
        surfaceContainer = CardSurface,
        surfaceContainerHigh = ElevatedSurface,
        surfaceContainerHighest = Color(0xFF26194A),
        outline = OutlineSubtle,
        outlineVariant = primary.copy(alpha = 0.28f),
        error = NeonRed,
        onError = Color.White
    )

    val extras = SensixExtras(
        glowColor = glow,
        accentSecondary = secondary,
        glowIntensity = preferences.glowIntensity,
        animationsEnabled = preferences.animationsEnabled,
        compactUi = preferences.compactUi
    )

    CompositionLocalProvider(LocalSensixExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SensixTypography,
            shapes = SensixShapes,
            content = content
        )
    }
}
