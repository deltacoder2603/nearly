package fyi.nearly.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

private val LightScheme = lightColorScheme(
    primary = Color.Black, onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E8E8), onPrimaryContainer = Color.Black,
    secondary = Color(0xFF2A2A2A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0F0F0), onSecondaryContainer = Color.Black,
    tertiary = Color.Black, onTertiary = Color.White,
    background = Color.White, onBackground = Color.Black,
    surface = Color.White, onSurface = Color.Black,
    surfaceVariant = Color(0xFFF3F3F3), onSurfaceVariant = Color(0xFF4A4A4A),
    outline = Color(0xFFBDBDBD), outlineVariant = Color(0xFFE0E0E0),
)

private val DarkScheme = darkColorScheme(
    primary = Color.White, onPrimary = Color.Black,
    primaryContainer = Color(0xFF2A2A2A), onPrimaryContainer = Color.White,
    secondary = Color(0xFFD6D6D6), onSecondary = Color.Black,
    secondaryContainer = Color(0xFF1A1A1A), onSecondaryContainer = Color.White,
    tertiary = Color.White, onTertiary = Color.Black,
    background = Color.Black, onBackground = Color.White,
    surface = Color(0xFF111111), onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1C), onSurfaceVariant = Color(0xFFBDBDBD),
    outline = Color(0xFF5A5A5A), outlineVariant = Color(0xFF2E2E2E),
)

private val NearlyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Root theme: high-contrast black and white. [darkTheme] defaults to the system
 *  setting; the in-app Theme selector overrides it. */
@Composable
fun NearlyTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    NearlyColors.snapshot = if (darkTheme) DarkNearlyPalette else LightNearlyPalette
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = NearlyTypography,
        shapes = NearlyShapes,
        content = content,
    )
}

/** Flat page fill — cheaper than a gradient and keeps scrolling smooth. */
@Composable
fun Modifier.nearlyScreenBackground(): Modifier {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return background(if (dark) Color.Black else Color.White)
}

/** Full-bleed screen scaffold with the themed fill behind [content]. */
@Composable
fun NearlyScreen(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().nearlyScreenBackground(), content = content)
}
