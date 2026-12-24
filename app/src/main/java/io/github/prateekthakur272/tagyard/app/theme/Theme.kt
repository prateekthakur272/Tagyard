package io.github.prateekthakur272.tagyard.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = BlueSoft,
    onPrimaryContainer = Blue,
    secondaryContainer = BlueSoft,
    onSecondaryContainer = Blue,
    background = Page,
    onBackground = Ink,
    surface = Page,
    onSurface = Ink,
    onSurfaceVariant = Muted,
    surfaceVariant = Side,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Side,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Border,
    outline = Muted,
    outlineVariant = Border,
)

private val DarkColors = darkColorScheme(
    primary = BlueDark,
    onPrimary = OnBlueDark,
    primaryContainer = SoftDark,
    onPrimaryContainer = BlueDark,
    secondaryContainer = SoftDark,
    onSecondaryContainer = BlueDark,
    background = PageDark,
    onBackground = TextDark,
    surface = PageDark,
    onSurface = TextDark,
    onSurfaceVariant = MutedDark,
    surfaceVariant = SideDark,
    surfaceContainerLowest = CardDark,
    surfaceContainerLow = CardDark,
    surfaceContainer = SideDark,
    surfaceContainerHigh = CardDark,
    surfaceContainerHighest = BorderDark,
    outline = MutedDark,
    outlineVariant = BorderDark,
)

@Composable
fun TagyardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = Shapes(large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(28.dp)),
        typography = TagyardTypography,
        content = content,
    )
}
