package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.ui.theme.*

/**
 * Walnut-framed cream victory plaque over the dimmed table: drawn trophy,
 * the winner's pawn standing by it, confetti and chunky game buttons.
 */
@Composable
fun VictoryDialog(
    winner: Player,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    val palette = paletteFor(winner.color)
    Dialog(onDismissRequest = { }) {
        WoodPanel(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(26.dp)),
            corner = 26.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(9.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Brush.verticalGradient(listOf(Ivory, Cream)))
                    .border(2.dp, Brass, RoundedCornerShape(19.dp))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) { drawConfetti() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(158.dp)) {
                        Canvas(modifier = Modifier.size(146.dp)) { drawTrophy() }
                        LudoGotiGraphic(
                            color = winner.color,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(58.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(30.dp).height(2.dp).background(Brass))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "VICTORY",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp,
                            color = Ink
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(Modifier.width(30.dp).height(2.dp).background(Brass))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = winner.name,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = palette.dark,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "has won the Ludo match",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Ink.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    GameButton(
                        text = "PLAY AGAIN",
                        onClick = onPlayAgain,
                        modifier = Modifier.fillMaxWidth(),
                        buttonHeight = 58.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GameButton(
                        text = "MAIN MENU",
                        onClick = onMainMenu,
                        modifier = Modifier.fillMaxWidth(),
                        face = WalnutLight,
                        edge = WalnutDark,
                        highlight = WalnutHighlight,
                        buttonHeight = 54.dp,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

/** Brass cup on a walnut plinth, red star on its belly. */
private fun DrawScope.drawTrophy() {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    // Glow and table shadow.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BrassLight.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(cx, h * 0.40f),
            radius = w * 0.52f
        ),
        radius = w * 0.52f,
        center = Offset(cx, h * 0.40f)
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(w * 0.20f, h * 0.93f),
        size = Size(w * 0.60f, h * 0.07f)
    )

    // Handles.
    val handleStroke = Stroke(width = w * 0.045f)
    drawArc(
        color = Brass,
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.13f, h * 0.17f),
        size = Size(w * 0.24f, h * 0.32f),
        style = handleStroke
    )
    drawArc(
        color = Brass,
        startAngle = 270f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.63f, h * 0.17f),
        size = Size(w * 0.24f, h * 0.32f),
        style = handleStroke
    )

    // Cup body.
    val cup = Path().apply {
        moveTo(w * 0.27f, h * 0.13f)
        lineTo(w * 0.73f, h * 0.13f)
        cubicTo(w * 0.73f, h * 0.38f, w * 0.66f, h * 0.54f, cx + w * 0.07f, h * 0.60f)
        lineTo(cx - w * 0.07f, h * 0.60f)
        cubicTo(w * 0.34f, h * 0.54f, w * 0.27f, h * 0.38f, w * 0.27f, h * 0.13f)
        close()
    }
    drawPath(
        cup,
        Brush.horizontalGradient(
            colors = listOf(BrassDark, Brass, BrassLight, Brass, BrassDark),
            startX = w * 0.27f, endX = w * 0.73f
        )
    )
    drawPath(cup, BrassDark, style = Stroke(width = 2.4f))
    // Rim and its dark mouth.
    drawOval(
        color = BrassDark,
        topLeft = Offset(w * 0.26f, h * 0.085f),
        size = Size(w * 0.48f, h * 0.085f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass)),
        topLeft = Offset(w * 0.26f, h * 0.075f),
        size = Size(w * 0.48f, h * 0.085f)
    )
    drawOval(
        color = Color(0xFF6E4A0E),
        topLeft = Offset(w * 0.30f, h * 0.092f),
        size = Size(w * 0.40f, h * 0.055f)
    )
    // Gloss streak and star.
    val gloss = Path().apply {
        moveTo(w * 0.36f, h * 0.18f)
        cubicTo(w * 0.36f, h * 0.34f, w * 0.39f, h * 0.46f, w * 0.43f, h * 0.53f)
        cubicTo(w * 0.40f, h * 0.42f, w * 0.42f, h * 0.30f, w * 0.43f, h * 0.18f)
        close()
    }
    drawPath(gloss, Color.White.copy(alpha = 0.55f))
    drawMiniStar(cx, h * 0.36f, w * 0.105f, w * 0.046f, LudoRed)
    drawCircle(Ivory, w * 0.020f, Offset(cx, h * 0.36f))

    // Stem, collar and walnut plinth with a brass plate.
    drawRect(
        brush = Brush.horizontalGradient(listOf(BrassDark, BrassLight, BrassDark)),
        topLeft = Offset(cx - w * 0.045f, h * 0.60f),
        size = Size(w * 0.09f, h * 0.13f)
    )
    drawOval(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
        topLeft = Offset(cx - w * 0.13f, h * 0.70f),
        size = Size(w * 0.26f, h * 0.07f)
    )
    drawWalnut(
        topLeft = Offset(w * 0.26f, h * 0.77f),
        panelSize = Size(w * 0.48f, h * 0.17f),
        corner = w * 0.035f
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass)),
        topLeft = Offset(cx - w * 0.13f, h * 0.815f),
        size = Size(w * 0.26f, h * 0.075f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawMiniStar(cx, h * 0.852f, w * 0.032f, w * 0.014f, BrassDark)
}

/** Deterministic confetti: jewel dots and slips, kept off the middle. */
private fun DrawScope.drawConfetti() {
    val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue, Brass)
    // x fraction, y fraction, colour index, isSlip
    val pieces = listOf(
        listOf(0.07f, 0.06f, 0f, 0f), listOf(0.18f, 0.13f, 3f, 1f),
        listOf(0.30f, 0.05f, 2f, 0f), listOf(0.70f, 0.05f, 1f, 1f),
        listOf(0.83f, 0.12f, 0f, 0f), listOf(0.93f, 0.07f, 4f, 1f),
        listOf(0.06f, 0.24f, 2f, 1f), listOf(0.94f, 0.26f, 3f, 0f),
        listOf(0.10f, 0.40f, 1f, 0f), listOf(0.91f, 0.42f, 2f, 1f),
        listOf(0.06f, 0.58f, 3f, 1f), listOf(0.95f, 0.60f, 0f, 0f),
        listOf(0.13f, 0.72f, 4f, 0f), listOf(0.88f, 0.74f, 1f, 0f),
        listOf(0.22f, 0.03f, 1f, 0f), listOf(0.60f, 0.08f, 0f, 0f),
        listOf(0.42f, 0.04f, 4f, 1f), listOf(0.08f, 0.88f, 0f, 0f),
        listOf(0.93f, 0.90f, 2f, 0f)
    )
    pieces.forEach { piece ->
        val x = size.width * piece[0]
        val y = size.height * piece[1]
        val color = colors[piece[2].toInt() % colors.size]
        if (piece[3] > 0.5f) {
            drawRoundRect(
                color = color.copy(alpha = 0.85f),
                topLeft = Offset(x - 9f, y - 4f),
                size = Size(18f, 8f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        } else {
            drawCircle(color.copy(alpha = 0.9f), radius = 6.5f, center = Offset(x, y))
            drawCircle(Color.White.copy(alpha = 0.55f), radius = 2f, center = Offset(x - 2f, y - 2f))
        }
    }
}
