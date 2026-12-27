package com.example.ludomobileapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.*

/**
 * Cream player pill: jewel stripe, drawn avatar bust in a brass ring,
 * home dots, and a gold rim plus red TURN tag for the player to move.
 */
@Composable
fun PlayerScoreCard(
    player: Player,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = paletteFor(player.color)
    val rimColor by animateColorAsState(
        targetValue = if (isActive) Brass else BrassDark.copy(alpha = 0.55f),
        animationSpec = tween(400),
        label = "rimColor"
    )
    val shape = RoundedCornerShape(17.dp)

    Box(
        modifier = modifier
            .height(58.dp)
            .shadow(
                elevation = if (isActive) 10.dp else 5.dp,
                shape = shape,
                spotColor = if (isActive) Brass else Color.Black
            )
            .background(
                Brush.verticalGradient(
                    if (isActive) listOf(Color.White, Ivory, Cream)
                    else listOf(Ivory, Cream.copy(alpha = 0.92f))
                ),
                shape
            )
            .border(if (isActive) 3.dp else 1.5.dp, rimColor, shape)
            .semantics(mergeDescendants = true) {
                contentDescription = buildString {
                    append("${player.name}, ${player.color.displayName}")
                    if (player.isBot) append(", computer player")
                    append(", ${player.finishedCount} of 4 pawns home")
                    if (isActive) append(", their turn")
                }
            }
    ) {
        // Jewel stripe down the leading edge.
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(8.dp)
                .fillMaxHeight()
                .background(
                    Brush.verticalGradient(listOf(palette.light, palette.main, palette.dark)),
                    RoundedCornerShape(topStart = 17.dp, bottomStart = 17.dp)
                )
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(start = 15.dp, end = 10.dp)
        ) {
            Canvas(modifier = Modifier.size(44.dp)) {
                drawPlayerAvatar(player.color, player.isBot)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    color = Ink,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (i in 1..4) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i <= player.finishedCount) {
                                            Brush.verticalGradient(listOf(palette.light, palette.main))
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(Cream, Color(0xFFD9C295))
                                            )
                                        }
                                    )
                                    .border(1.dp, BrassDark.copy(alpha = 0.75f), CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${player.finishedCount}/4",
                        color = Ink.copy(alpha = 0.68f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (player.isBot) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "BOT",
                            color = BrassDark,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (-8).dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Brush.verticalGradient(listOf(LudoRed, LudoRedDark)))
                    .border(1.dp, BrassLight, RoundedCornerShape(7.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "TURN",
                    color = Ivory,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

/**
 * Small drawn bust in a brass ring: skin, hair and a shirt in the seat
 * colour. Computer players get an antenna, ear caps and a shirt chip.
 */
private fun DrawScope.drawPlayerAvatar(color: PlayerColor, isBot: Boolean) {
    val palette = paletteFor(color)
    val w = size.width
    val h = size.height
    val center = Offset(w / 2f, h / 2f)
    val radius = size.minDimension / 2f

    val skin = when (color) {
        PlayerColor.RED -> Color(0xFFF1C27D)
        PlayerColor.GREEN -> Color(0xFFC68642)
        PlayerColor.YELLOW -> Color(0xFF8D5524)
        PlayerColor.BLUE -> Color(0xFFFFDBAC)
    }
    val hair = when (color) {
        PlayerColor.RED -> Color(0xFF2A1A10)
        PlayerColor.GREEN -> Color(0xFF14100C)
        PlayerColor.YELLOW -> Color(0xFF0F0C0A)
        PlayerColor.BLUE -> Color(0xFF5A3A1E)
    }

    drawCircle(Color.Black.copy(alpha = 0.30f), radius * 0.97f, Offset(center.x, center.y + 2f))
    drawCircle(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
        radius = radius,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(FeltCenter, FeltBase, FeltEdge),
            center = Offset(center.x, center.y - radius * 0.35f),
            radius = radius * 1.35f
        ),
        radius = radius * 0.89f,
        center = center
    )

    val clip = Path().apply {
        addOval(
            Rect(
                Offset(center.x - radius * 0.89f, center.y - radius * 0.89f),
                Size(radius * 1.78f, radius * 1.78f)
            )
        )
    }
    clipPath(clip) {
        val cx = center.x
        // Shirt and shoulders in the seat colour, ivory collar.
        drawOval(
            brush = Brush.verticalGradient(
                listOf(palette.light, palette.main, palette.dark),
                startY = h * 0.68f, endY = h
            ),
            topLeft = Offset(cx - w * 0.36f, h * 0.70f),
            size = Size(w * 0.72f, h * 0.52f)
        )
        val collar = Path().apply {
            moveTo(cx - w * 0.11f, h * 0.71f)
            lineTo(cx + w * 0.11f, h * 0.71f)
            lineTo(cx, h * 0.84f)
            close()
        }
        drawPath(collar, Ivory)
        // Neck and ears.
        drawRect(skin, Offset(cx - w * 0.07f, h * 0.58f), Size(w * 0.14f, h * 0.16f))
        drawRect(
            Color.Black.copy(alpha = 0.14f),
            Offset(cx - w * 0.07f, h * 0.58f), Size(w * 0.14f, h * 0.05f)
        )
        drawCircle(skin, w * 0.055f, Offset(cx - w * 0.225f, h * 0.46f))
        drawCircle(skin, w * 0.055f, Offset(cx + w * 0.225f, h * 0.46f))

        // Head.
        val headR = w * 0.235f
        val head = Offset(cx, h * 0.43f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(skin, skin.copy(alpha = 0.92f)),
                center = Offset(head.x - headR * 0.3f, head.y - headR * 0.3f),
                radius = headR * 1.5f
            ),
            radius = headR,
            center = head
        )
        // Hair: cap over the crown, a bun for yellow.
        if (color == PlayerColor.YELLOW) {
            drawCircle(hair, w * 0.10f, Offset(cx + w * 0.17f, h * 0.16f))
        }
        drawArc(
            color = hair,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(head.x - headR * 1.04f, head.y - headR * 1.12f),
            size = Size(headR * 2.08f, headR * 1.86f)
        )
        drawOval(
            color = hair,
            topLeft = Offset(head.x - headR * 1.04f, head.y - headR * 0.42f),
            size = Size(headR * 0.30f, headR * 0.85f)
        )
        drawOval(
            color = hair,
            topLeft = Offset(head.x + headR * 0.74f, head.y - headR * 0.42f),
            size = Size(headR * 0.30f, headR * 0.85f)
        )

        // Face.
        listOf(-1f, 1f).forEach { side ->
            val eyeX = cx + side * w * 0.085f
            drawLine(
                hair,
                Offset(eyeX - w * 0.045f, h * 0.405f),
                Offset(eyeX + w * 0.045f, h * 0.395f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
            drawCircle(Ink, w * 0.028f, Offset(eyeX, h * 0.45f))
            drawCircle(Color.White, w * 0.010f, Offset(eyeX - w * 0.010f, h * 0.44f))
            drawCircle(
                LudoRedLight.copy(alpha = 0.45f),
                w * 0.045f,
                Offset(cx + side * w * 0.14f, h * 0.525f)
            )
        }
        drawArc(
            color = Ink.copy(alpha = 0.8f),
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - w * 0.075f, h * 0.48f),
            size = Size(w * 0.15f, h * 0.11f),
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )

        if (isBot) {
            // Antenna, brass ear caps and a chip on the shirt.
            drawLine(
                Brass,
                Offset(cx, h * 0.20f), Offset(cx, h * 0.07f),
                strokeWidth = 3f, cap = StrokeCap.Round
            )
            drawCircle(BrassLight, w * 0.055f, Offset(cx, h * 0.06f))
            drawCircle(LudoRed, w * 0.030f, Offset(cx, h * 0.06f))
            listOf(-1f, 1f).forEach { side ->
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
                    topLeft = Offset(cx + side * w * 0.24f - w * 0.035f, h * 0.40f),
                    size = Size(w * 0.07f, h * 0.14f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
            drawRoundRect(
                color = FeltEdge,
                topLeft = Offset(cx - w * 0.085f, h * 0.86f),
                size = Size(w * 0.17f, h * 0.12f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Brass,
                topLeft = Offset(cx - w * 0.085f, h * 0.86f),
                size = Size(w * 0.17f, h * 0.12f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 2f)
            )
            drawCircle(LudoGreenLight, w * 0.028f, Offset(cx, h * 0.92f))
        }
    }

    drawCircle(BrassLight.copy(alpha = 0.8f), radius * 0.89f, center, style = Stroke(width = 1.6f))
}
