package com.example.ludomobileapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ivory dice resting in a walnut tray with a felt bed.
 * Optimized for 60-120 FPS buttery smooth animation without UI lag.
 */
@Composable
fun DiceView(
    diceValue: Int?,
    isRolling: Boolean,
    enabled: Boolean,
    playerColor: PlayerColor?,
    onRollClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1.0f) }

    var rollingFace by remember { mutableIntStateOf(6) }

    LaunchedEffect(isRolling) {
        if (isRolling) {
            val faceJob = launch {
                repeat(6) {
                    rollingFace = (1..6).random()
                    delay(45)
                }
            }
            val animJob = launch {
                scaleAnim.animateTo(1.18f, tween(120, easing = FastOutSlowInEasing))
                rotationAnim.animateTo(
                    targetValue = rotationAnim.value + 360f,
                    animationSpec = tween(durationMillis = 280, easing = LinearEasing)
                )
                scaleAnim.animateTo(1.0f, tween(100, easing = FastOutSlowInEasing))
            }
            faceJob.join()
            animJob.join()
        }
    }

    val glowAlpha = if (enabled && !isRolling) {
        val glowTransition = rememberInfiniteTransition(label = "diceGlow")
        val alpha by glowTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glowAlpha"
        )
        alpha
    } else 0f

    val valueToShow = if (isRolling) rollingFace else (diceValue ?: 6)
    val trayShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .width(260.dp)
            .height(90.dp)
            .shadow(10.dp, trayShape)
            .clip(trayShape)
    ) {
        // Walnut tray, brass trim, sunken felt bed.
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWalnut(Offset.Zero, size, 20.dp.toPx())
            val inset = 8.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.55f),
                topLeft = Offset(inset - 3f, inset - 3f),
                size = Size(size.width - (inset - 3f) * 2f, size.height - (inset - 3f) * 2f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(FeltCenter, FeltBase, FeltEdge),
                    center = Offset(size.width * 0.34f, size.height / 2f),
                    radius = size.width * 0.72f
                ),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
                topLeft = Offset(inset - 2f, inset - 2f),
                size = Size(size.width - (inset - 2f) * 2f, size.height - (inset - 2f) * 2f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = if (enabled) 3.5f else 2.2f)
            )
            val mid = inset / 2f + 1f
            listOf(
                Offset(mid + 4f, mid + 4f), Offset(size.width - mid - 4f, mid + 4f),
                Offset(mid + 4f, size.height - mid - 4f),
                Offset(size.width - mid - 4f, size.height - mid - 4f)
            ).forEach { drawBrassStud(it, 3.dp.toPx()) }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(74.dp)) {
                if (enabled && !isRolling) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    BrassLight.copy(alpha = glowAlpha),
                                    Brass.copy(alpha = glowAlpha * 0.40f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.width / 2f
                            ),
                            radius = size.width / 2f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .scale(scaleAnim.value)
                        .rotate(rotationAnim.value)
                        .semantics {
                            contentDescription = when {
                                isRolling -> "Dice rolling"
                                enabled -> "Dice showing $valueToShow, tap to roll"
                                else -> "Dice showing $valueToShow"
                            }
                        }
                        .clickable(
                            enabled = enabled && !isRolling,
                            role = Role.Button,
                            onClick = onRollClick
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawDiceCube(valueToShow, enabled)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (playerColor != null) {
                        LudoGotiGraphic(color = playerColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "DICE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.5.sp,
                        color = BrassLight
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when {
                        isRolling -> "ROLLING..."
                        enabled -> "TAP TO ROLL"
                        else -> "WAITING"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    color = if (enabled) Ivory else Cream.copy(alpha = 0.80f)
                )
                Text(
                    text = if (!isRolling && diceValue != null) "Rolled $diceValue" else "Six opens a pawn",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Cream.copy(alpha = 0.75f)
                )
            }
        }
    }
}

/** Ivory cube: lit top face, shaded side, recessed pips, red ace. */
private fun DrawScope.drawDiceCube(value: Int, enabled: Boolean) {
    val w = size.width
    val h = size.height
    val depth = w * 0.14f
    val frontLeft = 1f
    val frontTop = depth
    val frontRight = w - depth
    val frontBottom = h - 1f
    val frontW = frontRight - frontLeft
    val frontH = frontBottom - frontTop
    val corner = frontW * 0.18f

    // Table shadow.
    drawOval(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = Offset(w * 0.06f, h * 0.90f),
        size = Size(w * 0.88f, h * 0.10f)
    )

    // Top face.
    val top = Path().apply {
        moveTo(frontLeft + corner * 0.7f, frontTop)
        lineTo(frontLeft + corner * 0.7f + depth, 1f)
        lineTo(w - corner * 0.5f, 1f)
        lineTo(frontRight, frontTop)
        close()
    }
    drawPath(top, Brush.verticalGradient(listOf(Color.White, Ivory)))
    drawPath(top, BrassDark.copy(alpha = 0.65f), style = Stroke(width = 1.8f))

    // Shaded side face.
    val side = Path().apply {
        moveTo(frontRight, frontTop)
        lineTo(w - 1f, depth * 0.25f)
        lineTo(w - 1f, h - depth)
        lineTo(frontRight, frontBottom)
        close()
    }
    drawPath(side, Brush.verticalGradient(listOf(Cream, Color(0xFFCDB27F))))
    drawPath(side, BrassDark.copy(alpha = 0.65f), style = Stroke(width = 1.8f))

    // Front face.
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White, Ivory, Ivory, Cream),
            startY = frontTop, endY = frontBottom
        ),
        topLeft = Offset(frontLeft, frontTop),
        size = Size(frontW, frontH),
        cornerRadius = CornerRadius(corner, corner)
    )
    drawRoundRect(
        color = if (enabled) Brass else BrassDark.copy(alpha = 0.75f),
        topLeft = Offset(frontLeft, frontTop),
        size = Size(frontW, frontH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = if (enabled) 3.5f else 2.2f)
    )
    val inset = frontW * 0.055f
    drawRoundRect(
        color = Brass.copy(alpha = 0.50f),
        topLeft = Offset(frontLeft + inset, frontTop + inset),
        size = Size(frontW - inset * 2f, frontH - inset * 2f),
        cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f),
        style = Stroke(width = 1.4f)
    )

    fun pip(fx: Float, fy: Float, radius: Float, color: Color) {
        val center = Offset(frontLeft + frontW * fx, frontTop + frontH * fy)
        drawCircle(Color.White.copy(alpha = 0.9f), radius + 1.4f, Offset(center.x, center.y + 1.8f))
        drawCircle(Color.Black.copy(alpha = 0.30f), radius + 1.4f, Offset(center.x, center.y - 1.0f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, Ink),
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                radius = radius * 1.5f
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            Color.White.copy(alpha = 0.55f),
            radius * 0.26f,
            Offset(center.x - radius * 0.34f, center.y - radius * 0.38f)
        )
    }

    val r = frontW * 0.098f
    val l = 0.27f
    val c = 0.50f
    val right = 0.73f
    val t = 0.27f
    val b = 0.73f
    when (value) {
        1 -> pip(c, c, frontW * 0.165f, LudoRed)
        2 -> {
            pip(l, t, r, Ink); pip(right, b, r, Ink)
        }
        3 -> {
            pip(l, t, r, Ink); pip(c, c, r, LudoRed); pip(right, b, r, Ink)
        }
        4 -> {
            pip(l, t, r, Ink); pip(right, t, r, Ink); pip(l, b, r, Ink); pip(right, b, r, Ink)
        }
        5 -> {
            pip(l, t, r, Ink); pip(right, t, r, Ink); pip(c, c, r, LudoRed)
            pip(l, b, r, Ink); pip(right, b, r, Ink)
        }
        6 -> {
            pip(l, t, r, Ink); pip(right, t, r, Ink)
            pip(l, c, r, Ink); pip(right, c, r, Ink)
            pip(l, b, r, Ink); pip(right, b, r, Ink)
        }
    }
}
