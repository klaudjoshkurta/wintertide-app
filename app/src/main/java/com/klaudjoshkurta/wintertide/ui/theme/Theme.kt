package com.klaudjoshkurta.wintertide.ui.theme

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
data class NeoBrutalColors(
    val ink: Color,
    val shadow: Color,
    val dotPattern: Color,
    val stripePrimary: Color,
    val stripeSecondary: Color,
    val isDark: Boolean,
)

val LocalNeoBrutalColors = staticCompositionLocalOf {
    NeoBrutalColors(
        ink = PitchInk,
        shadow = PitchInk,
        dotPattern = Color(0x18111111),
        stripePrimary = HollyRed,
        stripeSecondary = PureSnow,
        isDark = false,
    )
}

private val BrutalChristmasLight = lightColorScheme(
    primary = HollyRed,
    onPrimary = PureSnow,
    primaryContainer = HollyRedSoft,
    onPrimaryContainer = PitchInk,
    secondary = PinePop,
    onSecondary = PureSnow,
    secondaryContainer = PinePopSoft,
    onSecondaryContainer = PitchInk,
    tertiary = TinselYellow,
    onTertiary = PitchInk,
    tertiaryContainer = TinselYellowSoft,
    onTertiaryContainer = PitchInk,
    background = EggnogCream,
    onBackground = PitchInk,
    surface = EggnogCream,
    onSurface = PitchInk,
    surfaceVariant = EggnogWarm,
    onSurfaceVariant = Color(0xFF3A3A3A),
    surfaceContainerLowest = PureSnow,
    surfaceContainerLow = Color(0xFFFFFBF2),
    surfaceContainer = EggnogWarm,
    surfaceContainerHigh = Color(0xFFEFE2CB),
    surfaceContainerHighest = Color(0xFFE6D5B8),
    outline = PitchInk,
    outlineVariant = PitchInk,
    error = HollyRed,
    onError = PureSnow,
)

private val BrutalChristmasDark = darkColorScheme(
    primary = HollyRedBright,
    onPrimary = PitchInk,
    primaryContainer = Color(0xFF4D1920),
    onPrimaryContainer = CreamInk,
    secondary = PinePopBright,
    onSecondary = PitchInk,
    secondaryContainer = Color(0xFF153D2A),
    onSecondaryContainer = CreamInk,
    tertiary = TinselYellow,
    onTertiary = PitchInk,
    tertiaryContainer = Color(0xFF473A0E),
    onTertiaryContainer = TinselYellow,
    background = CarbonPine,
    onBackground = CreamInk,
    surface = CarbonPine,
    onSurface = CreamInk,
    surfaceVariant = CarbonCard,
    onSurfaceVariant = CarbonMutedText,
    surfaceContainerLowest = CarbonCard,
    surfaceContainerLow = CarbonCard,
    surfaceContainer = CarbonCardHigh,
    surfaceContainerHigh = Color(0xFF284237),
    surfaceContainerHighest = Color(0xFF325244),
    outline = CreamInk,
    outlineVariant = Color(0xFF4E6B5D),
    error = HollyRedBright,
    onError = PitchInk,
)

val WintertideShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Composable
fun WintertideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BrutalChristmasDark else BrutalChristmasLight
    val brutalColors = if (darkTheme) {
        NeoBrutalColors(
            ink = CreamInk,
            shadow = Color(0xFF050A08),
            dotPattern = Color(0x1AFAF5E8),
            stripePrimary = HollyRedBright,
            stripeSecondary = CarbonCardHigh,
            isDark = true,
        )
    } else {
        NeoBrutalColors(
            ink = PitchInk,
            shadow = PitchInk,
            dotPattern = Color(0x16111111),
            stripePrimary = HollyRed,
            stripeSecondary = PureSnow,
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalNeoBrutalColors provides brutalColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WintertideTypography,
            shapes = WintertideShapes,
            content = content,
        )
    }
}
