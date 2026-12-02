package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ScholarExtendedColors(
    val urgentBg: Color,
    val urgentText: Color,
    val soonBg: Color,
    val soonText: Color,
    val fundedBg: Color,
    val fundedText: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val cardBorder: Color
)

private val LightExtendedColors = ScholarExtendedColors(
    urgentBg = CoralContainerLight,
    urgentText = CoralAlert,
    soonBg = AmberContainerLight,
    soonText = AmberWarm,
    fundedBg = MintContainerLight,
    fundedText = EmeraldMint,
    heroScrimStart = Color(0xD90B0F1A),
    heroScrimEnd = Color(0x881E1B4B),
    cardBorder = SubtleOutline
)

private val DarkExtendedColors = ScholarExtendedColors(
    urgentBg = CoralContainerDark,
    urgentText = CoralBright,
    soonBg = AmberContainerDark,
    soonText = AmberBright,
    fundedBg = MintContainerDark,
    fundedText = NeonMint,
    heroScrimStart = Color(0xE6070A12),
    heroScrimEnd = Color(0x991E1B4B),
    cardBorder = SubtleOutlineDark
)

val LocalScholarColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = OnIndigoContainerLight,
    secondary = EmeraldMint,
    onSecondary = Color.White,
    secondaryContainer = MintContainerLight,
    onSecondaryContainer = OnMintContainerLight,
    tertiary = CoralAlert,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = OnCoralContainerLight,
    background = ChalkBackground,
    onBackground = InkPrimary,
    surface = PureSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = SlateSecondary,
    outline = SubtleOutline,
    outlineVariant = SubtleOutline,
    error = CoralAlert,
    errorContainer = CoralContainerLight,
    onErrorContainer = OnCoralContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PeriwinkleBright,
    onPrimary = ObsidianBackground,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = OnIndigoContainerDark,
    secondary = NeonMint,
    onSecondary = ObsidianBackground,
    secondaryContainer = MintContainerDark,
    onSecondaryContainer = OnMintContainerDark,
    tertiary = CoralBright,
    onTertiary = ObsidianBackground,
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = OnCoralContainerDark,
    background = ObsidianBackground,
    onBackground = MistTextPrimary,
    surface = SlateSurfaceDark,
    onSurface = MistTextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = MistTextSecondary,
    outline = SubtleOutlineDark,
    outlineVariant = SubtleOutlineDark,
    error = CoralBright,
    errorContainer = CoralContainerDark,
    onErrorContainer = OnCoralContainerDark
)

val ScholarShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ScholarPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalScholarColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ScholarTypography,
            shapes = ScholarShapes,
            content = content
        )
    }
}
