package fyi.nearly.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Nearly mark: a geometric N inside two proximity rings. Monochrome so the
 * header can tint it for light and dark themes.
 */
val NearlyLogo: ImageVector by lazy { buildNearlyLogo() }

private fun buildNearlyLogo(): ImageVector =
    ImageVector.Builder(
        name = "NearlyLogo",
        defaultWidth = 108.dp,
        defaultHeight = 108.dp,
        viewportWidth = 108f,
        viewportHeight = 108f,
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(
                "M54,14c22.1,0 40,17.9 40,40s-17.9,40 -40,40 -40,-17.9 -40,-40 17.9,-40 40,-40z",
            ).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 3.2f,
        )
        addPath(
            pathData = PathParser().parsePathString(
                "M54,26c15.5,0 28,12.5 28,28s-12.5,28 -28,28 -28,-12.5 -28,-28 12.5,-28 28,-28z",
            ).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.4f,
        )
        addPath(
            pathData = PathParser().parsePathString(
                "M38,74V34h8.2l15.6,26.4V34H70v40h-8.1L46.2,47.4V74H38z",
            ).toNodes(),
            fill = SolidColor(Color.Black),
            stroke = null,
            strokeLineWidth = 0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
        )
    }.build()
