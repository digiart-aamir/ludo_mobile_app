package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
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
import com.example.ludomobileapp.ui.theme.LudoBlue
import com.example.ludomobileapp.ui.theme.LudoBlueDark
import com.example.ludomobileapp.ui.theme.LudoBlueLight
import com.example.ludomobileapp.ui.theme.LudoGreen
import com.example.ludomobileapp.ui.theme.LudoGreenDark
import com.example.ludomobileapp.ui.theme.LudoGreenLight
import com.example.ludomobileapp.ui.theme.LudoRed
import com.example.ludomobileapp.ui.theme.LudoRedDark
import com.example.ludomobileapp.ui.theme.LudoRedLight
import com.example.ludomobileapp.ui.theme.LudoYellow
import com.example.ludomobileapp.ui.theme.LudoYellowDark
import com.example.ludomobileapp.ui.theme.LudoYellowLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom 3D Ludo Goti (Pawn/Coin) graphic rendered on Compose Canvas.
 */
@Composable
fun LudoGotiGraphic(
    color: PlayerColor,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawLudoGoti(color)
    }
}

fun DrawScope.drawLudoGoti(playerColor: PlayerColor) {
    val (primary, dark, light) = when (playerColor) {
        PlayerColor.RED -> Triple(LudoRed, LudoRedDark, LudoRedLight)
        PlayerColor.GREEN -> Triple(LudoGreen, LudoGreenDark, LudoGreenLight)
        PlayerColor.YELLOW -> Triple(LudoYellow, LudoYellowDark, LudoYellowLight)
        PlayerColor.BLUE -> Triple(LudoBlue, LudoBlueDark, LudoBlueLight)
    }

    val w = size.width
    val h = size.height
    val centerX = w / 2f

    // 1. Drop Shadow under base
    drawOval(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(w * 0.12f, h * 0.82f),
        size = Size(w * 0.76f, h * 0.16f)
    )

    // 2. Base Pedestal Rim (Bottom Disc)
    val baseY = h * 0.82f
    val baseWidth = w * 0.72f
    val baseHeight = h * 0.14f

    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(dark, Color.Black.copy(alpha = 0.6f))
        ),
        topLeft = Offset(centerX - baseWidth / 2f, baseY),
        size = Size(baseWidth, baseHeight)
    )

    // Base upper highlight ring
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(light.copy(alpha = 0.8f), primary)
        ),
        topLeft = Offset(centerX - (baseWidth * 0.9f) / 2f, baseY - h * 0.02f),
        size = Size(baseWidth * 0.9f, baseHeight * 0.8f)
    )

    // 3. Pawn Skirt (Conical Body)
    val skirtPath = Path().apply {
        moveTo(centerX - w * 0.18f, h * 0.42f) // Neck left
        cubicTo(
            centerX - w * 0.2f, h * 0.58f,
            centerX - w * 0.32f, h * 0.76f,
            centerX - baseWidth * 0.42f, baseY + baseHeight * 0.3f
        ) // Skirt left curve
        lineTo(centerX + baseWidth * 0.42f, baseY + baseHeight * 0.3f) // Bottom width
        cubicTo(
            centerX + w * 0.32f, h * 0.76f,
            centerX + w * 0.2f, h * 0.58f,
            centerX + w * 0.18f, h * 0.42f
        ) // Skirt right curve
        close()
    }

    drawPath(
        path = skirtPath,
        brush = Brush.horizontalGradient(
            colors = listOf(dark, primary, light.copy(alpha = 0.9f), primary, dark)
        )
    )

    // 4. Neck Collar Ring
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), primary, dark)
        ),
        topLeft = Offset(centerX - w * 0.22f, h * 0.38f),
        size = Size(w * 0.44f, h * 0.08f)
    )

    // 5. Head Sphere
    val headRadius = w * 0.26f
    val headCenter = Offset(centerX, h * 0.28f)

    // Main sphere gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(light, primary, dark),
            center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f),
            radius = headRadius * 1.4f
        ),
        radius = headRadius,
        center = headCenter
    )

    // Specular highlight spot on top-left of head
    drawCircle(
        color = Color.White.copy(alpha = 0.75f),
        radius = headRadius * 0.32f,
        center = Offset(headCenter.x - headRadius * 0.35f, headCenter.y - headRadius * 0.35f)
    )

    // Outer crisp rim highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.3f),
        radius = headRadius,
        center = headCenter,
        style = Stroke(width = w * 0.025f)
    )

    // 6. Crown/Star Emblem on Skirt Body
    val starCenterY = h * 0.64f
    drawMiniStar(
        centerX = centerX,
        centerY = starCenterY,
        outerRadius = w * 0.08f,
        innerRadius = w * 0.035f,
        fillColor = Color.White.copy(alpha = 0.9f)
    )
}

fun DrawScope.drawMiniStar(
    centerX: Float,
    centerY: Float,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * PI / 5 - PI / 2
        val x = (centerX + r * cos(angle)).toFloat()
        val y = (centerY + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, fillColor)
}
