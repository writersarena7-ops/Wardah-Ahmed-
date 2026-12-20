package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkBrandPink,
    onPrimary = DarkOnPink,
    primaryContainer = DarkPinkContainer,
    onPrimaryContainer = DarkOnPinkContainer,
    secondary = DarkWhiteSecondary,
    onSecondary = DarkOnWhiteSecondary,
    secondaryContainer = DarkCharcoalContainer,
    onSecondaryContainer = DarkOnCharcoalContainer,
    tertiary = DarkLightPinkTertiary,
    onTertiary = DarkOnLightPink,
    tertiaryContainer = DarkLightPinkContainer,
    onTertiaryContainer = DarkOnLightPinkContainer,
    background = TrueBlackBg,
    onBackground = CrispWhiteInk,
    surface = CharcoalSurface,
    onSurface = CrispWhiteInk,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = DarkMutedBlush,
    surfaceContainerLowest = TrueBlackBg,
    surfaceContainerLow = CharcoalSurfaceLow,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalSurfaceVariant,
    surfaceContainerHighest = CharcoalSurfaceHigh,
    outline = DarkBlushOutline,
    outlineVariant = DarkBlushOutlineVariant,
    error = DarkErrorCrimson
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPinkDeep,
    onPrimary = OnPinkWhite,
    primaryContainer = LightPinkContainer,
    onPrimaryContainer = OnLightPinkContainer,
    secondary = InkBlackSecondary,
    onSecondary = OnInkBlack,
    secondaryContainer = BlushNeutralContainer,
    onSecondaryContainer = OnBlushNeutral,
    tertiary = BrandPink,
    onTertiary = OnPinkWhite,
    tertiaryContainer = SoftRoseContainer,
    onTertiaryContainer = OnSoftRoseContainer,
    background = PureWhiteBg,
    onBackground = EditorialBlack,
    surface = CardWhiteSurface,
    onSurface = EditorialBlack,
    surfaceVariant = SoftBlushVariant,
    onSurfaceVariant = MutedCharcoal,
    surfaceContainerLowest = PureWhiteBg,
    surfaceContainerLow = SoftBlushLow,
    surfaceContainer = CardWhiteSurface,
    surfaceContainerHigh = SoftBlushVariant,
    surfaceContainerHighest = SoftBlushHigh,
    outline = BlushOutline,
    outlineVariant = BlushOutlineVariant,
    error = ErrorCrimson
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WriterArenaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
