package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WonderLightColorScheme = lightColorScheme(
    primary = SkyRoyal,
    onPrimary = InkOnColor,
    primaryContainer = SkyCloudBg,
    onPrimaryContainer = SkyRoyalDark,
    secondary = SunshineGold,
    onSecondary = InkDeep,
    secondaryContainer = SunshineLight,
    onSecondaryContainer = InkDeep,
    tertiary = BerryCoral,
    onTertiary = InkOnColor,
    tertiaryContainer = ColorTokens.TertiaryContainer,
    onTertiaryContainer = InkDeep,
    background = SkyCloudBg,
    onBackground = InkDeep,
    surface = CardWhite,
    onSurface = InkDeep,
    surfaceVariant = SkyCloudBg,
    onSurfaceVariant = InkMuted,
    outline = SoftBorder,
    error = BerryCoralDark,
    onError = InkOnColor,
)

private object ColorTokens {
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFFFFE4EA)
}

val WonderShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun WonderKidsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WonderLightColorScheme,
        typography = WonderTypography,
        shapes = WonderShapes,
        content = content,
    )
}
