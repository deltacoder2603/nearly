package fyi.nearly.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Monochrome Nearly palette. [NearlyTheme] swaps [snapshot] before children draw
 * so Canvas/DrawScope call sites can read the same tokens without a composable
 * getter. Accents invert with light/dark so black-and-white stays readable.
 */
data class NearlyPalette(
    val Blue: Color,
    val Pink: Color,
    val Cream: Color,
    val Ink: Color,
    val Mist: Color,
    val Gold: Color,
    val dark: Boolean,
)

internal val LightNearlyPalette = NearlyPalette(
    Blue = Color.Black,
    Pink = Color(0xFF2A2A2A),
    Cream = Color.White,
    Ink = Color.Black,
    Mist = Color.White,
    Gold = Color.Black,
    dark = false,
)

internal val DarkNearlyPalette = NearlyPalette(
    Blue = Color.White,
    Pink = Color(0xFFD6D6D6),
    Cream = Color.Black,
    Ink = Color.White,
    Mist = Color.Black,
    Gold = Color.White,
    dark = true,
)

object NearlyColors {
    internal var snapshot: NearlyPalette = LightNearlyPalette

    val Blue: Color get() = snapshot.Blue
    val Pink: Color get() = snapshot.Pink
    val Cream: Color get() = snapshot.Cream
    val Ink: Color get() = snapshot.Ink
    val Mist: Color get() = snapshot.Mist
    val Gold: Color get() = snapshot.Gold

    private val proximityStops = listOf(
        0.00f to Color(0xFFB5B5B5),
        0.45f to Color(0xFF7A7A7A),
        0.75f to Color(0xFF3A3A3A),
        1.00f to Color(0xFF111111),
    )

    private val proximityStopsDark = listOf(
        0.00f to Color(0xFF4A4A4A),
        0.45f to Color(0xFF8A8A8A),
        0.75f to Color(0xFFC8C8C8),
        1.00f to Color(0xFFF2F2F2),
    )

    /**
     * Greyscale proximity in [0f, 1f]. Far is quieter; close is the strongest
     * contrast against the current theme.
     */
    fun proximity(fraction: Float, dark: Boolean = false): Color {
        val stops = if (dark) proximityStopsDark else proximityStops
        val f = fraction.coerceIn(0f, 1f)
        for (i in 0 until stops.lastIndex) {
            val (p0, c0) = stops[i]
            val (p1, c1) = stops[i + 1]
            if (f <= p1) {
                val t = if (p1 == p0) 0f else (f - p0) / (p1 - p0)
                return lerp(c0, c1, t)
            }
        }
        return stops.last().second
    }
}
