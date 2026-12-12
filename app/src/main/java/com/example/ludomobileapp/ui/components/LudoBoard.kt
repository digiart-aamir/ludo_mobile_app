package com.example.ludomobileapp.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.BoardCoordinates
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GridPos
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.model.Token
import com.example.ludomobileapp.ui.theme.BoardBackground
import com.example.ludomobileapp.ui.theme.BoardGridLine
import com.example.ludomobileapp.ui.theme.LudoBlue
import com.example.ludomobileapp.ui.theme.LudoBlueDark
import com.example.ludomobileapp.ui.theme.LudoGreen
import com.example.ludomobileapp.ui.theme.LudoGreenDark
import com.example.ludomobileapp.ui.theme.LudoRed
import com.example.ludomobileapp.ui.theme.LudoRedDark
import com.example.ludomobileapp.ui.theme.LudoYellow
import com.example.ludomobileapp.ui.theme.LudoYellowDark
import com.example.ludomobileapp.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LudoBoard(
    gameState: GameState,
    onTokenClick: (tokenId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(20.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                )
            )
            .border(6.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
            .padding(6.dp)
    ) {
        val boardSizeDp = maxWidth
        val cellSizeDp = boardSizeDp / 15f

        // 1. Draw Canvas background grid, home bases, tracks, stars, center victory box
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellPx = size.width / 15f

            // Fill Board Base Grid Background
            drawRect(BoardBackground, Offset(0f, 0f), Size(size.width, size.height))

            // Draw 6x6 Corner Homes with Gradients
            drawCornerHome(cellPx, 0f, 0f, LudoRed, LudoRedDark)
            drawCornerHome(cellPx, 9f, 0f, LudoGreen, LudoGreenDark)
            drawCornerHome(cellPx, 9f, 9f, LudoYellow, LudoYellowDark)
            drawCornerHome(cellPx, 0f, 9f, LudoBlue, LudoBlueDark)

            // Inner White Platforms with 3D Sockets
            drawHomeBaseInner(cellPx, 0f, 0f, LudoRed)
            drawHomeBaseInner(cellPx, 9f, 0f, LudoGreen)
            drawHomeBaseInner(cellPx, 9f, 9f, LudoYellow)
            drawHomeBaseInner(cellPx, 0f, 9f, LudoBlue)

            // Home Stretches
            for (col in 1..5) {
                drawRect(LudoRed, Offset(cellPx * col, cellPx * 7), Size(cellPx, cellPx))
            }
            for (row in 1..5) {
                drawRect(LudoGreen, Offset(cellPx * 7, cellPx * row), Size(cellPx, cellPx))
            }
            for (col in 9..13) {
                drawRect(LudoYellow, Offset(cellPx * col, cellPx * 7), Size(cellPx, cellPx))
            }
            for (row in 9..13) {
                drawRect(LudoBlue, Offset(cellPx * 7, cellPx * row), Size(cellPx, cellPx))
            }

            // Start Tiles
            drawRect(LudoRed, Offset(cellPx * 1, cellPx * 6), Size(cellPx, cellPx))
            drawRect(LudoGreen, Offset(cellPx * 8, cellPx * 1), Size(cellPx, cellPx))
            drawRect(LudoYellow, Offset(cellPx * 13, cellPx * 8), Size(cellPx, cellPx))
            drawRect(LudoBlue, Offset(cellPx * 6, cellPx * 13), Size(cellPx, cellPx))

            // Start Arrows pointing onto the track
            drawStartArrow(cellPx, 1f, 6f, PlayerColor.RED)
            drawStartArrow(cellPx, 8f, 1f, PlayerColor.GREEN)
            drawStartArrow(cellPx, 13f, 8f, PlayerColor.YELLOW)
            drawStartArrow(cellPx, 6f, 13f, PlayerColor.BLUE)

            // Center Victory Zone Triangles (6..9, 6..9)
            val centerLeft = cellPx * 6
            val centerRight = cellPx * 9
            val centerTop = cellPx * 6
            val centerBottom = cellPx * 9
            val centerMidX = cellPx * 7.5f
            val centerMidY = cellPx * 7.5f

            // Red Triangle
            drawPath(Path().apply {
                moveTo(centerLeft, centerTop)
                lineTo(centerLeft, centerBottom)
                lineTo(centerMidX, centerMidY)
                close()
            }, LudoRed)

            // Green Triangle
            drawPath(Path().apply {
                moveTo(centerLeft, centerTop)
                lineTo(centerRight, centerTop)
                lineTo(centerMidX, centerMidY)
                close()
            }, LudoGreen)

            // Yellow Triangle
            drawPath(Path().apply {
                moveTo(centerRight, centerTop)
                lineTo(centerRight, centerBottom)
                lineTo(centerMidX, centerMidY)
                close()
            }, LudoYellow)

            // Blue Triangle
            drawPath(Path().apply {
                moveTo(centerLeft, centerBottom)
                lineTo(centerRight, centerBottom)
                lineTo(centerMidX, centerMidY)
                close()
            }, LudoBlue)

            // Center Victory Gold Frame
            drawRect(
                color = StarGold,
                topLeft = Offset(centerLeft, centerTop),
                size = Size(centerRight - centerLeft, centerBottom - centerTop),
                style = Stroke(width = 4f)
            )

            // Center Crown Emblem
            drawMiniStar(
                centerX = centerMidX,
                centerY = centerMidY,
                outerRadius = cellPx * 0.45f,
                innerRadius = cellPx * 0.22f,
                fillColor = StarGold
            )
            drawCircle(
                color = Color.White,
                radius = cellPx * 0.15f,
                center = Offset(centerMidX, centerMidY)
            )

            // Grid Lines
            for (i in 0..15) {
                drawLine(BoardGridLine, Offset(i * cellPx, 0f), Offset(i * cellPx, size.height), strokeWidth = 1.5f)
                drawLine(BoardGridLine, Offset(0f, i * cellPx), Offset(size.width, i * cellPx), strokeWidth = 1.5f)
            }

            // Safe Stars
            drawSafeStar(cellPx, 1f, 6f)  // Red Start
            drawSafeStar(cellPx, 6f, 2f)  // Safe Star 1
            drawSafeStar(cellPx, 8f, 1f)  // Green Start
            drawSafeStar(cellPx, 12f, 6f) // Safe Star 2
            drawSafeStar(cellPx, 13f, 8f) // Yellow Start
            drawSafeStar(cellPx, 8f, 12f) // Safe Star 3
            drawSafeStar(cellPx, 6f, 13f) // Blue Start
            drawSafeStar(cellPx, 2f, 8f)  // Safe Star 4
        }

        // 2. Render Interactive Tokens on Top
        val currentPlayer = gameState.currentPlayer
        val movableTokenIds = gameState.movableTokenIds

        val tokenPosMap = mutableMapOf<GridPos, MutableList<Pair<Token, Boolean>>>()

        gameState.players.forEach { player ->
            player.tokens.forEach { token ->
                val pos = BoardCoordinates.getTokenGridPos(token)
                val isMovable = (player.color == currentPlayer?.color) && (token.id in movableTokenIds)
                tokenPosMap.getOrPut(pos) { mutableListOf() }.add(Pair(token, isMovable))
            }
        }

        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.22f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )

        tokenPosMap.forEach { (gridPos, tokenList) ->
            val stackCount = tokenList.size
            tokenList.forEachIndexed { index, (token, isMovable) ->
                val (offsetX, offsetY) = calculateTokenOffset(index, stackCount, cellSizeDp)

                val targetX = (gridPos.col * cellSizeDp.value).dp + offsetX
                val targetY = (gridPos.row * cellSizeDp.value).dp + offsetY

                val animX by animateFloatAsState(
                    targetValue = targetX.value,
                    animationSpec = tween(350, easing = FastOutSlowInEasing),
                    label = "tokenX"
                )
                val animY by animateFloatAsState(
                    targetValue = targetY.value,
                    animationSpec = tween(350, easing = FastOutSlowInEasing),
                    label = "tokenY"
                )

                TokenView(
                    token = token,
                    isMovable = isMovable,
                    pulseScale = if (isMovable) pulseScale else 1.0f,
                    cellSizeDp = cellSizeDp,
                    stackCount = if (index == tokenList.lastIndex && stackCount > 1) stackCount else 1,
                    onClick = { if (isMovable) onTokenClick(token.id) },
                    modifier = Modifier.offset(x = animX.dp, y = animY.dp)
                )
            }
        }
    }
}

@Composable
private fun TokenView(
    token: Token,
    isMovable: Boolean,
    pulseScale: Float,
    cellSizeDp: Dp,
    stackCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokenSize = cellSizeDp * 0.88f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(tokenSize)
            .clickable(enabled = isMovable, onClick = onClick)
    ) {
        if (isMovable) {
            Box(
                modifier = Modifier
                    .size(tokenSize * pulseScale)
                    .clip(CircleShape)
                    .background(
                        when (token.color) {
                            PlayerColor.RED -> LudoRed.copy(alpha = 0.45f)
                            PlayerColor.GREEN -> LudoGreen.copy(alpha = 0.45f)
                            PlayerColor.YELLOW -> LudoYellow.copy(alpha = 0.45f)
                            PlayerColor.BLUE -> LudoBlue.copy(alpha = 0.45f)
                        }
                    )
            )
        }

        // Custom 3D Ludo Goti Graphic
        LudoGotiGraphic(
            color = token.color,
            modifier = Modifier.size(tokenSize * 0.9f)
        )

        // Stacked count badge if multiple tokens on same cell
        if (stackCount > 1) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A))
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Text(
                    text = "x$stackCount",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun calculateTokenOffset(index: Int, total: Int, cellSize: Dp): Pair<Dp, Dp> {
    if (total <= 1) return Pair(cellSize * 0.06f, cellSize * 0.06f)
    val spread = cellSize * 0.16f
    return when (index % 4) {
        0 -> Pair(0.dp, 0.dp)
        1 -> Pair(spread, spread)
        2 -> Pair(0.dp, spread)
        else -> Pair(spread, 0.dp)
    }
}

private fun DrawScope.drawCornerHome(cellPx: Float, col: Float, row: Float, primary: Color, dark: Color) {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(primary, dark)),
        topLeft = Offset(cellPx * col, cellPx * row),
        size = Size(cellPx * 6f, cellPx * 6f),
        cornerRadius = CornerRadius(12f, 12f)
    )
}

private fun DrawScope.drawHomeBaseInner(cellPx: Float, startCol: Float, startRow: Float, color: Color) {
    // 3D Sunken White Platform
    val platformLeft = cellPx * (startCol + 1f)
    val platformTop = cellPx * (startRow + 1f)
    val platformSize = cellPx * 4f

    drawRoundRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(platformLeft, platformTop),
        size = Size(platformSize, platformSize),
        cornerRadius = CornerRadius(16f, 16f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(platformLeft + 4f, platformTop + 4f),
        size = Size(platformSize - 8f, platformSize - 8f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // 4 Pawn Sockets (Sunken slots)
    val circleRadius = cellPx * 0.6f

    val socketOffsets = listOf(
        Offset(cellPx * (startCol + 1.8f), cellPx * (startRow + 1.8f)),
        Offset(cellPx * (startCol + 3.8f), cellPx * (startRow + 1.8f)),
        Offset(cellPx * (startCol + 1.8f), cellPx * (startRow + 3.8f)),
        Offset(cellPx * (startCol + 3.8f), cellPx * (startRow + 3.8f))
    )

    socketOffsets.forEach { center ->
        // Inset shadow rim
        drawCircle(
            color = Color.Black.copy(alpha = 0.2f),
            radius = circleRadius + 3f,
            center = center
        )
        // Main socket background
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.15f), color.copy(alpha = 0.4f)),
                center = center,
                radius = circleRadius
            ),
            radius = circleRadius,
            center = center
        )
        // Colored border ring
        drawCircle(
            color = color,
            radius = circleRadius,
            center = center,
            style = Stroke(width = 3f)
        )
    }
}

private fun DrawScope.drawStartArrow(cellPx: Float, col: Float, row: Float, color: PlayerColor) {
    val centerX = cellPx * col + cellPx / 2f
    val centerY = cellPx * row + cellPx / 2f
    val arrowSize = cellPx * 0.35f

    val path = Path()
    when (color) {
        PlayerColor.RED -> {
            path.moveTo(centerX - arrowSize, centerY - arrowSize / 2f)
            path.lineTo(centerX + arrowSize / 2f, centerY)
            path.lineTo(centerX - arrowSize, centerY + arrowSize / 2f)
        }
        PlayerColor.GREEN -> {
            path.moveTo(centerX - arrowSize / 2f, centerY + arrowSize)
            path.lineTo(centerX, centerY - arrowSize / 2f)
            path.lineTo(centerX + arrowSize / 2f, centerY + arrowSize)
        }
        PlayerColor.YELLOW -> {
            path.moveTo(centerX + arrowSize, centerY - arrowSize / 2f)
            path.lineTo(centerX - arrowSize / 2f, centerY)
            path.lineTo(centerX + arrowSize, centerY + arrowSize / 2f)
        }
        PlayerColor.BLUE -> {
            path.moveTo(centerX - arrowSize / 2f, centerY - arrowSize)
            path.lineTo(centerX, centerY + arrowSize / 2f)
            path.lineTo(centerX + arrowSize / 2f, centerY - arrowSize)
        }
    }
    path.close()
    drawPath(path, Color.White.copy(alpha = 0.7f))
}

private fun DrawScope.drawSafeStar(cellPx: Float, col: Float, row: Float) {
    val centerX = cellPx * col + cellPx / 2f
    val centerY = cellPx * row + cellPx / 2f
    val outerRadius = cellPx * 0.36f
    val innerRadius = cellPx * 0.16f

    // Star Drop Shadow
    drawMiniStar(centerX + 2f, centerY + 2f, outerRadius, innerRadius, Color.Black.copy(alpha = 0.3f))
    // Main Star
    drawMiniStar(centerX, centerY, outerRadius, innerRadius, StarGold)

    // White Inner Outline
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = i * PI / 5 - PI / 2
        val x = (centerX + r * cos(angle)).toFloat()
        val y = (centerY + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, Color.White, style = Stroke(width = 2.5f))
}
