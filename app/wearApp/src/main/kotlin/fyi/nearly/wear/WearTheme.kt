package fyi.nearly.wear

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

/** Watch colour system: black-and-white, OLED-first. */
object NearlyWear {
    val Blue = Color.White
    val Background = Color.Black
    val Surface = Color(0xFF161616)
    val Ink = Color.Black
    val Cream = Color.White
    val Rose = Color(0xFFD0D0D0)
    val Amber = Color(0xFF9A9A9A)
}

private val NearlyWearColors = Colors(
    primary = NearlyWear.Blue,
    primaryVariant = Color(0xFFBDBDBD),
    secondary = NearlyWear.Surface,
    secondaryVariant = Color(0xFF2A2A2A),
    background = NearlyWear.Background,
    surface = NearlyWear.Surface,
    error = NearlyWear.Rose,
    onPrimary = NearlyWear.Ink,
    onSecondary = NearlyWear.Cream,
    onBackground = NearlyWear.Cream,
    onSurface = NearlyWear.Cream,
    onSurfaceVariant = Color(0xFFBDBDBD),
    onError = NearlyWear.Ink,
)

@Composable
fun NearlyWearTheme(content: @Composable () -> Unit) =
    MaterialTheme(colors = NearlyWearColors, content = content)
