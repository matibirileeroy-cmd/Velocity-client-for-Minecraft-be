package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VelocitySemanticColors(
    val voidBg: Color = CharcoalVoid,
    val panelSurface: Color = CharcoalPanel,
    val cardElevated: Color = CharcoalCard,
    val glassSurface: Color = CharcoalGlass,
    val borderSubtle: Color = CharcoalBorder,
    val accentOrange: Color = VibrantOrange,
    val emberOrange: Color = EmberOrange,
    val neonCyan: Color = ElectricCyan,
    val neonEmerald: Color = VenomEmerald,
    val roastCrimson: Color = CrimsonRoast,
    val warningAmber: Color = CyberAmber,
    val pulseViolet: Color = VioletPulse,
    val textPrimary: Color = IceWhite,
    val textMuted: Color = SteelMuted,
    val textDim: Color = DimSlate
)

val LocalVelocityColors = staticCompositionLocalOf { VelocitySemanticColors() }

private val VelocityDarkColorScheme = darkColorScheme(
    primary = VibrantOrange,
    onPrimary = CharcoalVoid,
    primaryContainer = OrangeMuted,
    onPrimaryContainer = EmberOrange,
    secondary = VenomEmerald,
    onSecondary = CharcoalVoid,
    secondaryContainer = EmeraldMuted,
    onSecondaryContainer = VenomEmerald,
    tertiary = ElectricCyan,
    onTertiary = CharcoalVoid,
    background = CharcoalVoid,
    onBackground = IceWhite,
    surface = CharcoalPanel,
    onSurface = IceWhite,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLowest = CharcoalVoid,
    surfaceContainerLow = CharcoalPanel,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalGlass,
    surfaceContainerHighest = CharcoalGlass,
    outline = CharcoalBorder,
    outlineVariant = DimSlate,
    error = CrimsonRoast,
    onError = IceWhite,
    errorContainer = CrimsonMuted,
    onErrorContainer = CrimsonRoast
)

private val VelocityShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun VelocityClientTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalVelocityColors provides VelocitySemanticColors()) {
        MaterialTheme(
            colorScheme = VelocityDarkColorScheme,
            typography = VelocityTypography,
            shapes = VelocityShapes,
            content = content
        )
    }
}
