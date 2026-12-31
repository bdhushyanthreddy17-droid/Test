package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PaddyGreen,
    onPrimary = Color.White,
    primaryContainer = LeafMintContainer,
    onPrimaryContainer = OnLeafMint,
    secondary = MonsoonBlue,
    onSecondary = Color.White,
    secondaryContainer = MonsoonBlueContainer,
    onSecondaryContainer = OnMonsoonBlueContainer,
    tertiary = CoralAccent,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = OnCoralContainer,
    error = WarningCrimson,
    onError = Color.White,
    errorContainer = WarningSurface,
    onErrorContainer = WarningCrimson,
    background = WarmWhiteBg,
    onBackground = InkDark,
    surface = PureWhiteSurface,
    onSurface = InkDark,
    surfaceVariant = SoftGreenSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = HairlineOutline,
    outlineVariant = SoftDivider
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF063216),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = LeafMintContainer,
    secondary = Color(0xFF8ED6A6),
    onSecondary = Color(0xFF0B3019),
    secondaryContainer = Color(0xFF1F452C),
    onSecondaryContainer = FieldEmeraldContainer,
    tertiary = HarvestGoldBright,
    onTertiary = Color(0xFF3E2600),
    tertiaryContainer = Color(0xFF5A3B00),
    onTertiaryContainer = HarvestGoldContainer,
    error = Color(0xFFFFB4A1),
    onError = Color(0xFF5C1504),
    errorContainer = Color(0xFF471E12),
    onErrorContainer = Color(0xFFFFDAD1),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF283B2E)
)

val RaithuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RaithuSevaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep bright, high-contrast green & white theme consistent by default for outdoor readability
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = RaithuShapes,
        content = content
    )
}
