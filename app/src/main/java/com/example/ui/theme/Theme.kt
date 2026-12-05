package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ProLinkLightColorScheme = lightColorScheme(
    primary = ProLinkNavy,
    onPrimary = ProLinkWhite,
    primaryContainer = ProLinkSoftSurface,
    onPrimaryContainer = ProLinkNavy,
    secondary = ProLinkActionBlue,
    onSecondary = ProLinkWhite,
    secondaryContainer = ProLinkLightBluePill,
    onSecondaryContainer = ProLinkNavy,
    tertiary = ProLinkAmber,
    onTertiary = ProLinkWhite,
    tertiaryContainer = ProLinkAmberSoft,
    onTertiaryContainer = ProLinkAmberText,
    background = ProLinkWhite,
    onBackground = ProLinkNavy,
    surface = ProLinkWhite,
    onSurface = ProLinkNavy,
    surfaceVariant = ProLinkSoftSurface,
    onSurfaceVariant = ProLinkMutedText,
    outline = ProLinkSoftBorder,
    outlineVariant = ProLinkInputBorder,
    error = ProLinkDangerRed,
    onError = ProLinkWhite,
    errorContainer = ProLinkDangerBg,
    onErrorContainer = ProLinkDangerRed
)

val ProLinkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BidxProLinkTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ProLinkLightColorScheme,
        typography = ProLinkTypography,
        shapes = ProLinkShapes,
        content = content
    )
}
