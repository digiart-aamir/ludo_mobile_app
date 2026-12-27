package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.*
import kotlin.math.sin

/**
 * The shared "royal table" set dressing: stitched felt, grained walnut,
 * brass studs, the crest/ribbon logo and chunky 3D game buttons. All of
 * it is code-drawn on Canvas; there are no image assets and no emoji.
 */

data class PlayerPalette(val main: Color, val dark: Color, val light: Color)

fun paletteFor(color: PlayerColor): PlayerPalette = when (color) {
    PlayerColor.RED -> PlayerPalette(LudoRed, LudoRedDark, LudoRedLight)
    PlayerColor.GREEN -> PlayerPalette(LudoGreen, LudoGreenDark, LudoGreenLight)
    PlayerColor.YELLOW -> PlayerPalette(LudoYellow, LudoYellowDark, LudoYellowLight)
    PlayerColor.BLUE -> PlayerPalette(LudoBlue, LudoBlueDark, LudoBlueLight)
}

/** Full-screen felt table with the screen content laid on top of it. */
@Composable
fun RoyalFeltBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) { drawFelt() }
        content()
    }
}

fun DrawScope.drawFelt() {
    val w = size.width
    val h = size.height
    // Lamp-lit centre falling off to the dark edge of the table.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(FeltCenter, FeltBase, FeltEdge),
            center = Offset(w / 2f, h * 0.36f),
            radius = maxOf(w, h) * 0.80f
        ),
        size = size
    )
    // Diamond stitching, faint brass thread.
    val step = 54.dp.toPx()
    val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 7f), 0f)
    val stitch = BrassLight.copy(alpha = 0.10f)
    var x = -h
    while (x < w) {
        drawLine(stitch, Offset(x, 0f), Offset(x + h, h), strokeWidth = 1.2f, pathEffect = dash)
        x += step
    }
    var x2 = 0f
    while (x2 < w + h) {
        drawLine(stitch, Offset(x2, 0f), Offset(x2 - h, h), strokeWidth = 1.2f, pathEffect = dash)
        x2 += step
    }
    // Vignette.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.38f)),
            center = Offset(w / 2f, h * 0.42f),
            radius = maxOf(w, h) * 0.74f
        ),
        size = size
    )
}

/**
 * Walnut panel with code-drawn grain: wavy dark/highlight lines following
 * the board direction, a couple of knots on larger panels, and a lit top
 * edge. [vertical] runs the grain top-to-bottom (board side rails).
 */
fun DrawScope.drawWalnut(topLeft: Offset, panelSize: Size, corner: Float, vertical: Boolean = false) {
    val x0 = topLeft.x
    val y0 = topLeft.y
    val w = panelSize.width
    val h = panelSize.height
    drawRoundRect(
        brush = if (vertical) {
            Brush.horizontalGradient(
                colors = listOf(WalnutLight, Walnut, WalnutDark),
                startX = x0, endX = x0 + w
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(WalnutLight, Walnut, WalnutDark),
                startY = y0, endY = y0 + h
            )
        },
        topLeft = topLeft,
        size = panelSize,
        cornerRadius = CornerRadius(corner, corner)
    )

    val clip = Path().apply {
        addRoundRect(RoundRect(Rect(topLeft, panelSize), CornerRadius(corner, corner)))
    }
    clipPath(clip) {
        val fractions = listOf(0.09f, 0.21f, 0.34f, 0.46f, 0.58f, 0.70f, 0.82f, 0.93f)
        fractions.forEachIndexed { index, fraction ->
            val darkLine = index % 2 == 0
            val lineColor = if (darkLine) {
                WalnutDark.copy(alpha = 0.55f)
            } else {
                WalnutHighlight.copy(alpha = 0.40f)
            }
            val amplitude = (if (vertical) w else h) * 0.035f + 1.5f
            val path = Path()
            for (i in 0..8) {
                val t = i / 8f
                val wave = sin((t * 5.2f + index * 1.7f).toDouble()).toFloat() * amplitude
                val px = if (vertical) x0 + w * fraction + wave else x0 + w * t
                val py = if (vertical) y0 + h * t else y0 + h * fraction + wave
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, lineColor, style = Stroke(width = if (darkLine) 2.4f else 1.6f))
        }
        // Knots, only where the panel is big enough to carry them.
        if (panelSize.minDimension > 42.dp.toPx()) {
            listOf(Offset(x0 + w * 0.20f, y0 + h * 0.36f), Offset(x0 + w * 0.78f, y0 + h * 0.70f))
                .forEach { knot ->
                    for (ring in 3 downTo 1) {
                        drawOval(
                            color = WalnutDark.copy(alpha = 0.35f),
                            topLeft = Offset(knot.x - ring * 7f, knot.y - ring * 4f),
                            size = Size(ring * 14f, ring * 8f),
                            style = Stroke(width = 1.8f)
                        )
                    }
                    drawCircle(WalnutDark.copy(alpha = 0.7f), radius = 3.5f, center = knot)
                }
        }
        // Lit top edge, shaded bottom edge.
        drawLine(
            WalnutHighlight.copy(alpha = 0.8f),
            Offset(x0, y0 + 1.5f), Offset(x0 + w, y0 + 1.5f), strokeWidth = 3f
        )
        drawLine(
            Color.Black.copy(alpha = 0.45f),
            Offset(x0, y0 + h - 1.5f), Offset(x0 + w, y0 + h - 1.5f), strokeWidth = 3f
        )
    }
}

/** A polished brass stud / screw head. */
fun DrawScope.drawBrassStud(center: Offset, radius: Float) {
    drawCircle(Color.Black.copy(alpha = 0.45f), radius, Offset(center.x, center.y + radius * 0.18f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BrassLight, Brass, BrassDark),
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
            radius = radius * 1.7f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        Color.White.copy(alpha = 0.75f),
        radius = radius * 0.26f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.38f)
    )
}

/** Walnut panel as a composable surface; the caller pads its content. */
@Composable
fun WoodPanel(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .border(1.5.dp, WalnutDark, RoundedCornerShape(corner))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawWalnut(Offset.Zero, size, corner.toPx())
        }
        content()
    }
}

/**
 * Chunky 3D game button: lit face, solid bottom edge that the face sinks
 * into when pressed, brass rim and heavy letterspaced label.
 */
@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    face: Color = LudoGreen,
    edge: Color = LudoGreenDark,
    highlight: Color = LudoGreenLight,
    textColor: Color = Ivory,
    buttonHeight: Dp = 58.dp,
    fontSize: TextUnit = 17.sp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(buttonHeight)
            .clip(shape)
            .background(edge)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (pressed) 2.dp else 7.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(highlight, face, face, edge)))
                .border(1.5.dp, Brass.copy(alpha = 0.85f), shape)
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = fontSize,
                    letterSpacing = 1.6.sp,
                    color = textColor,
                    shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 2.5f), 2f)
                )
            )
        }
    }
}

/** Brass shield crest: dice in the middle, red and blue pawns flanking it. */
fun DrawScope.drawCrest() {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    fun shield(left: Float, right: Float, top: Float, bottom: Float): Path = Path().apply {
        moveTo(left, top + h * 0.10f)
        quadraticBezierTo(cx, top - h * 0.07f, right, top + h * 0.10f)
        lineTo(right, h * 0.54f)
        quadraticBezierTo(right, h * 0.84f, cx, bottom)
        quadraticBezierTo(left, h * 0.84f, left, h * 0.54f)
        close()
    }

    // Drop shadow, brass rim, felt field, brass pinstripe.
    drawPath(shield(w * 0.21f, w * 0.79f, h * 0.07f, h * 1.0f), Color.Black.copy(alpha = 0.35f))
    drawPath(
        shield(w * 0.20f, w * 0.80f, h * 0.04f, h * 0.98f),
        Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark))
    )
    drawPath(
        shield(w * 0.245f, w * 0.755f, h * 0.10f, h * 0.93f),
        Brush.verticalGradient(listOf(FeltCenter, FeltBase, FeltEdge))
    )
    drawPath(
        shield(w * 0.285f, w * 0.715f, h * 0.15f, h * 0.885f),
        Brass.copy(alpha = 0.75f),
        style = Stroke(width = 1.8f)
    )

    drawMiniStar(cx, h * 0.20f, h * 0.075f, h * 0.033f, BrassLight)

    // Ivory dice, five up, red centre pip.
    val dice = h * 0.44f
    val diceLeft = cx - dice / 2f
    val diceTop = h * 0.34f
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(diceLeft + 2f, diceTop + 4f),
        size = Size(dice, dice),
        cornerRadius = CornerRadius(dice * 0.20f, dice * 0.20f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White, Ivory, Cream),
            startY = diceTop, endY = diceTop + dice
        ),
        topLeft = Offset(diceLeft, diceTop),
        size = Size(dice, dice),
        cornerRadius = CornerRadius(dice * 0.20f, dice * 0.20f)
    )
    drawRoundRect(
        color = BrassDark,
        topLeft = Offset(diceLeft, diceTop),
        size = Size(dice, dice),
        cornerRadius = CornerRadius(dice * 0.20f, dice * 0.20f),
        style = Stroke(width = 2.2f)
    )
    val pip = dice * 0.095f
    listOf(0.26f to 0.26f, 0.74f to 0.26f, 0.26f to 0.74f, 0.74f to 0.74f).forEach { (px, py) ->
        drawCircle(Ink, pip, Offset(diceLeft + dice * px, diceTop + dice * py))
    }
    drawCircle(LudoRed, pip * 1.2f, Offset(cx, diceTop + dice / 2f))

    // Flanking pawns, standing proud of the shield.
    drawLudoGotiIn(PlayerColor.RED, Offset(w * 0.015f, h * 0.26f), Size(w * 0.30f, h * 0.72f))
    drawLudoGotiIn(PlayerColor.BLUE, Offset(w * 0.685f, h * 0.26f), Size(w * 0.30f, h * 0.72f))
}

/**
 * The wordmark: crest, huge gold-ivory LUDO with a hard drop shadow, and
 * CLUB on a red ribbon banner.
 */
@Composable
fun LudoLogo(
    modifier: Modifier = Modifier,
    titleSize: TextUnit = 62.sp,
    showTagline: Boolean = true
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Canvas(
            modifier = Modifier.size(
                width = (titleSize.value * 1.85f).dp,
                height = (titleSize.value * 1.24f).dp
            )
        ) { drawCrest() }

        val logoStyle = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = titleSize,
            lineHeight = titleSize * 1.02f,
            letterSpacing = 3.sp
        )
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "LUDO",
                style = logoStyle.copy(color = Color.Black.copy(alpha = 0.65f)),
                modifier = Modifier.offset(y = 5.dp)
            )
            Text(
                text = "LUDO",
                style = logoStyle.copy(color = BrassDark),
                modifier = Modifier.offset(y = 2.5.dp)
            )
            Text(
                text = "LUDO",
                style = logoStyle.copy(
                    brush = Brush.verticalGradient(listOf(Color.White, Ivory, BrassLight, Brass)),
                    shadow = Shadow(Color.Black.copy(alpha = 0.35f), Offset(0f, 2f), 3f)
                )
            )
        }

        // Red ribbon banner.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(y = (-4).dp)
                .size(width = (titleSize.value * 3.3f).dp, height = 38.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val tail = w * 0.13f
                // Folded tails.
                listOf(true, false).forEach { isLeft ->
                    val edgeX = if (isLeft) 0f else w
                    val innerX = if (isLeft) tail + w * 0.05f else w - tail - w * 0.05f
                    val notchX = if (isLeft) w * 0.045f else w - w * 0.045f
                    val path = Path().apply {
                        moveTo(edgeX, h * 0.22f)
                        lineTo(innerX, h * 0.22f)
                        lineTo(innerX, h * 0.94f)
                        lineTo(edgeX, h * 0.94f)
                        lineTo(notchX, h * 0.58f)
                        close()
                    }
                    drawPath(path, LudoRedDark)
                }
                // Main band with brass pinstripes.
                drawRect(
                    brush = Brush.verticalGradient(listOf(LudoRedLight, LudoRed, LudoRed, LudoRedDark)),
                    topLeft = Offset(tail, 0f),
                    size = Size(w - tail * 2f, h * 0.86f)
                )
                drawLine(BrassLight, Offset(tail, 3f), Offset(w - tail, 3f), strokeWidth = 2.4f)
                drawLine(Brass, Offset(tail, h * 0.86f - 3f), Offset(w - tail, h * 0.86f - 3f), strokeWidth = 2.4f)
                drawBrassStud(Offset(tail + w * 0.045f, h * 0.43f), h * 0.10f)
                drawBrassStud(Offset(w - tail - w * 0.045f, h * 0.43f), h * 0.10f)
            }
            Text(
                text = "CLUB",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    letterSpacing = 9.sp,
                    color = Ivory,
                    shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 2f), 2f)
                ),
                modifier = Modifier.offset(x = 4.dp, y = (-3).dp)
            )
        }

        if (showTagline) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(26.dp).height(1.5.dp).background(Brass.copy(alpha = 0.8f)))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "THE ROYAL TABLE GAME",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = Cream.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(Modifier.width(26.dp).height(1.5.dp).background(Brass.copy(alpha = 0.8f)))
            }
        }
    }
}
