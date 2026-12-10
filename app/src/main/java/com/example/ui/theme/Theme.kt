package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PrimaryEmerald,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = DeepForestGreen,
    secondary = MediumGreen,
    onSecondary = Color.White,
    secondaryContainer = LuxuryGoldSoft,
    onSecondaryContainer = DeepForestGreen,
    tertiary = LuxuryGold,
    onTertiary = DeepForestGreen,
    background = MintSurface,
    onBackground = TextDarkGreen,
    surface = Color.White,
    onSurface = TextDarkGreen,
    surfaceVariant = MintContainer,
    onSurfaceVariant = TextMutedGreen,
    outline = MintBorder,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldVibrant,
    onPrimary = Color.White,
    primaryContainer = PrimaryEmerald,
    onPrimaryContainer = MintLightText,
    secondary = LuxuryGold,
    onSecondary = DeepForestGreen,
    secondaryContainer = DarkForestCard,
    onSecondaryContainer = LuxuryGold,
    tertiary = LuxuryGold,
    onTertiary = DeepForestGreen,
    background = DarkForestBackground,
    onBackground = MintLightText,
    surface = DarkForestSurface,
    onSurface = MintLightText,
    surfaceVariant = DarkForestCard,
    onSurfaceVariant = MutedMintText,
    outline = MediumGreen,
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val GreenPropertiesShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GreenPropertiesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GreenPropertiesShapes,
        content = content
    )
}
