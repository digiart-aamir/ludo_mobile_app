package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.Brass
import com.example.ludomobileapp.ui.theme.BrassDark
import com.example.ludomobileapp.ui.theme.BrassLight
import com.example.ludomobileapp.ui.theme.Ivory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Glossy royal-table pawn, drawn in code: ivory rim, jewel body, brass
 * collar and base ring, specular head and a soft table shadow.
 */
@Composable
fun LudoGotiGraphic(
    color: PlayerColor,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawLudoGoti(color)
    }
}

fun DrawScope.drawLudoGoti(playerColor: PlayerColor) {
    drawLudoGotiIn(playerColor, Offset.Zero, size)
}

/** Same pawn placed inside an arbitrary box, for crests and medallions. */
fun DrawScope.drawLudoGotiIn(playerColor: PlayerColor, topLeft: Offset, pawnSize: Size) {
    val palette = paletteFor(playerColor)
    val primary = palette.main
    val dark = palette.dark
    val light = palette.light

    val x0 = topLeft.x
    val y0 = topLeft.y
    val w = pawnSize.width
    val h = pawnSize.height
    val centerX = x0 + w / 2f

    // Table shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.38f),
        topLeft = Offset(x0 + w * 0.10f, y0 + h * 0.84f),
        size = Size(w * 0.80f, h * 0.15f)
    )

    // Base pedestal: ivory rim, dark jewel disc, brass ring
    val baseY = y0 + h * 0.80f
    val baseWidth = w * 0.74f
    val baseHeight = h * 0.16f
    drawOval(
        color = Ivory,
        topLeft = Offset(centerX - baseWidth / 2f - w * 0.025f, baseY - h * 0.015f),
        size = Size(baseWidth + w * 0.05f, baseHeight + h * 0.03f)
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(dark, Color.Black.copy(alpha = 0.72f)),
            startY = baseY,
            endY = baseY + baseHeight
        ),
        topLeft = Offset(centerX - baseWidth / 2f, baseY),
        size = Size(baseWidth, baseHeight)
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(BrassLight, Brass, BrassDark),
            startY = baseY - h * 0.02f,
            endY = baseY + baseHeight * 0.72f
        ),
        topLeft = Offset(centerX - baseWidth * 0.46f, baseY - h * 0.02f),
        size = Size(baseWidth * 0.92f, baseHeight * 0.72f)
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(light, primary, dark),
            startY = baseY - h * 0.035f,
            endY = baseY + baseHeight * 0.55f
        ),
        topLeft = Offset(centerX - baseWidth * 0.40f, baseY - h * 0.035f),
        size = Size(baseWidth * 0.80f, baseHeight * 0.58f)
    )

    // Skirt / conical body
    val skirtPath = Path().apply {
        moveTo(centerX - w * 0.17f, y0 + h * 0.42f)
        cubicTo(
            centerX - w * 0.19f, y0 + h * 0.58f,
            centerX - w * 0.31f, y0 + h * 0.75f,
            centerX - baseWidth * 0.42f, baseY + baseHeight * 0.28f
        )
        lineTo(centerX + baseWidth * 0.42f, baseY + baseHeight * 0.28f)
        cubicTo(
            centerX + w * 0.31f, y0 + h * 0.75f,
            centerX + w * 0.19f, y0 + h * 0.58f,
            centerX + w * 0.17f, y0 + h * 0.42f
        )
        close()
    }
    // Ivory rim first; the fill covers its inner half.
    drawPath(skirtPath, Ivory, style = Stroke(width = w * 0.07f))
    drawPath(
        path = skirtPath,
        brush = Brush.horizontalGradient(
            colors = listOf(dark, primary, light, primary, dark),
            startX = centerX - w * 0.34f,
            endX = centerX + w * 0.34f
        )
    )
    // Long gloss streak down the left of the skirt
    val gloss = Path().apply {
        moveTo(centerX - w * 0.10f, y0 + h * 0.46f)
        cubicTo(
            centerX - w * 0.13f, y0 + h * 0.60f,
            centerX - w * 0.17f, y0 + h * 0.72f,
            centerX - w * 0.15f, y0 + h * 0.79f
        )
        cubicTo(
            centerX - w * 0.07f, y0 + h * 0.70f,
            centerX - w * 0.05f, y0 + h * 0.57f,
            centerX - w * 0.04f, y0 + h * 0.46f
        )
        close()
    }
    drawPath(gloss, Color.White.copy(alpha = 0.38f))

    // Brass collar
    drawOval(
        color = Ivory,
        topLeft = Offset(centerX - w * 0.235f, y0 + h * 0.365f),
        size = Size(w * 0.47f, h * 0.105f)
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(BrassLight, Brass, BrassDark),
            startY = y0 + h * 0.375f,
            endY = y0 + h * 0.46f
        ),
        topLeft = Offset(centerX - w * 0.22f, y0 + h * 0.375f),
        size = Size(w * 0.44f, h * 0.085f)
    )

    // Head sphere with ivory rim
    val headRadius = w * 0.255f
    val headCenter = Offset(centerX, y0 + h * 0.27f)
    drawCircle(color = Ivory, radius = headRadius + w * 0.028f, center = headCenter)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, light, primary, dark),
            center = Offset(headCenter.x - headRadius * 0.38f, headCenter.y - headRadius * 0.40f),
            radius = headRadius * 1.65f
        ),
        radius = headRadius,
        center = headCenter
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = headRadius * 0.28f,
        center = Offset(headCenter.x - headRadius * 0.36f, headCenter.y - headRadius * 0.40f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = headRadius * 0.12f,
        center = Offset(headCenter.x + headRadius * 0.42f, headCenter.y + headRadius * 0.48f)
    )

    // Brass star on the skirt
    drawMiniStar(
        centerX = centerX,
        centerY = y0 + h * 0.65f,
        outerRadius = w * 0.085f,
        innerRadius = w * 0.037f,
        fillColor = BrassLight
    )
}

fun starPath(centerX: Float, centerY: Float, outerRadius: Float, innerRadius: Float): Path {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * PI / 5 - PI / 2
        val x = (centerX + r * cos(angle)).toFloat()
        val y = (centerY + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

fun DrawScope.drawMiniStar(
    centerX: Float,
    centerY: Float,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color
) {
    drawPath(starPath(centerX, centerY, outerRadius, innerRadius), fillColor)
}
