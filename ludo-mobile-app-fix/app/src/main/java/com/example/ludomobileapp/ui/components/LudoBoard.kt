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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.BoardCoordinates
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GridPos
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.model.Token
import com.example.ludomobileapp.ui.theme.*

/**
 * The physical board on the royal table: thick grained walnut frame with
 * brass trim and corner studs, ivory playing surface, beveled cells,
 * jewel corner bases with cream platforms and sunken sockets, brass safe
 * stars and a brass centre medallion.
 *
 * Geometry is unchanged: the same exact 15x15 grid and
 * [BoardCoordinates] positions as before, only the dressing is new.
 * The frame sits outside the 15x15 surface, so no cell moves.
 */
private val FrameWidth = 13.dp

@Composable
fun LudoBoard(
    gameState: GameState,
    onTokenClick: (tokenId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(18.dp, RoundedCornerShape(22.dp))
    ) {
        val boardSizeDp = maxWidth - FrameWidth * 2
        val cellSizeDp = boardSizeDp / 15f

        // Walnut frame, brass trim and studs.
        Canvas(modifier = Modifier.fillMaxSize()) { drawBoardFrame() }

        Box(modifier = Modifier.fillMaxSize().padding(FrameWidth)) {
            // 1. Static playing surface: grid, bases, stretches, stars, centre.
            Canvas(modifier = Modifier.fillMaxSize()) { drawBoardSurface() }

            // 2. Interactive tokens on top.
            val currentPlayer = gameState.currentPlayer
            val movableTokenIds = gameState.movableTokenIds

            val tokenPosMap = mutableMapOf<GridPos, MutableList<Pair<Token, Boolean>>>()

            gameState.players.forEach { player ->
                player.tokens.forEach { token ->
                    val pos = BoardCoordinates.getTokenGridPos(token)
                    val isMovable = currentPlayer?.isBot == false &&
                            player.color == currentPlayer.color && token.id in movableTokenIds
                    tokenPosMap.getOrPut(pos) { mutableListOf() }.add(Pair(token, isMovable))
                }
            }

            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.24f,
                animationSpec = infiniteRepeatable(
                    animation = tween(500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseScale"
            )

            tokenPosMap.forEach { (gridPos, tokenList) ->
                val stackCount = tokenList.size
                tokenList.forEachIndexed { index, (token, isMovable) ->
                    key(token.color, token.id) {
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
            .then(
                if (isMovable) {
                    Modifier
                        .semantics {
                            contentDescription =
                                "${token.color.displayName} pawn ${token.id + 1}, tap to move"
                        }
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        if (isMovable) {
            // Pulsing brass ring under the lifted pawn.
            Box(
                modifier = Modifier
                    .size(tokenSize)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(Brass.copy(alpha = 0.38f))
                    .border(2.5.dp, BrassLight, CircleShape)
            )
        }

        LudoGotiGraphic(
            color = token.color,
            modifier = Modifier
                .offset(y = if (isMovable) (-3).dp else 0.dp)
                .size(tokenSize * 0.94f)
        )

        // Stacked count badge if multiple tokens share a cell.
        if (stackCount > 1) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(BrassLight, Brass)))
                    .border(1.dp, BrassDark, CircleShape)
            ) {
                Text(
                    text = "x$stackCount",
                    color = Ink,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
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

// ---------------------------------------------------------------- frame

private fun DrawScope.drawBoardFrame() {
    val w = size.width
    val h = size.height
    val frame = FrameWidth.toPx()
    // Top and bottom rails run the full width; side rails join between them
    // with their grain turned, like a mitred wooden frame.
    drawWalnut(Offset.Zero, size, 22.dp.toPx())
    drawWalnut(Offset(0f, frame), Size(frame, h - frame * 2f), 0f, vertical = true)
    drawWalnut(Offset(w - frame, frame), Size(frame, h - frame * 2f), 0f, vertical = true)

    // Dark groove, then the brass inner trim the surface sits in.
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(frame - 5f, frame - 5f),
        size = Size(w - (frame - 5f) * 2f, h - (frame - 5f) * 2f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 5f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
        topLeft = Offset(frame - 3f, frame - 3f),
        size = Size(w - (frame - 3f) * 2f, h - (frame - 3f) * 2f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 3.5f)
    )

    // Corner and mid-rail studs.
    val mid = frame / 2f
    val stud = frame * 0.21f
    listOf(
        Offset(mid, mid), Offset(w - mid, mid),
        Offset(mid, h - mid), Offset(w - mid, h - mid),
        Offset(w / 2f, mid), Offset(w / 2f, h - mid),
        Offset(mid, h / 2f), Offset(w - mid, h / 2f)
    ).forEach { drawBrassStud(it, stud) }
}

// -------------------------------------------------------------- surface

private fun DrawScope.drawBoardSurface() {
    val cellPx = size.width / 15f

    drawRect(BoardBackground, Offset(0f, 0f), Size(size.width, size.height))

    // Ivory cross of track cells (everything that is not a corner or centre).
    for (row in 0..14) {
        for (col in 0..14) {
            val inCross = col in 6..8 || row in 6..8
            val inCentre = col in 6..8 && row in 6..8
            if (inCross && !inCentre) drawIvoryCell(cellPx, col, row)
        }
    }

    // Jewel corner bases: red top-left, green top-right, yellow
    // bottom-right, blue bottom-left.
    drawCornerHome(cellPx, 0f, 0f, PlayerColor.RED)
    drawCornerHome(cellPx, 9f, 0f, PlayerColor.GREEN)
    drawCornerHome(cellPx, 9f, 9f, PlayerColor.YELLOW)
    drawCornerHome(cellPx, 0f, 9f, PlayerColor.BLUE)

    // Home stretches, exactly the cells the engine walks.
    for (col in 1..5) drawJewelCell(cellPx, col, 7, PlayerColor.RED)
    for (row in 1..5) drawJewelCell(cellPx, 7, row, PlayerColor.GREEN)
    for (col in 9..13) drawJewelCell(cellPx, col, 7, PlayerColor.YELLOW)
    for (row in 9..13) drawJewelCell(cellPx, 7, row, PlayerColor.BLUE)

    // Start tiles.
    drawJewelCell(cellPx, 1, 6, PlayerColor.RED)
    drawJewelCell(cellPx, 8, 1, PlayerColor.GREEN)
    drawJewelCell(cellPx, 13, 8, PlayerColor.YELLOW)
    drawJewelCell(cellPx, 6, 13, PlayerColor.BLUE)

    // Home-entrance chevrons on the track cells that turn into each stretch.
    drawDirectionMark(cellPx, 0f, 7f, PlayerColor.RED, LudoRed, 0.30f)
    drawDirectionMark(cellPx, 7f, 0f, PlayerColor.GREEN, LudoGreen, 0.30f)
    drawDirectionMark(cellPx, 14f, 7f, PlayerColor.YELLOW, LudoYellowDark, 0.30f)
    drawDirectionMark(cellPx, 7f, 14f, PlayerColor.BLUE, LudoBlue, 0.30f)

    // Start arrows pointing onto the track, under the safe stars.
    drawDirectionMark(cellPx, 1f, 6f, PlayerColor.RED, Ivory.copy(alpha = 0.9f), 0.44f)
    drawDirectionMark(cellPx, 8f, 1f, PlayerColor.GREEN, Ivory.copy(alpha = 0.9f), 0.44f)
    drawDirectionMark(cellPx, 13f, 8f, PlayerColor.YELLOW, Ivory.copy(alpha = 0.9f), 0.44f)
    drawDirectionMark(cellPx, 6f, 13f, PlayerColor.BLUE, Ivory.copy(alpha = 0.9f), 0.44f)

    drawCentre(cellPx)

    // Safe stars: the four starts and the four plain safe cells.
    drawSafeStar(cellPx, 1f, 6f, onJewel = true)   // Red start
    drawSafeStar(cellPx, 6f, 2f, onJewel = false)
    drawSafeStar(cellPx, 8f, 1f, onJewel = true)   // Green start
    drawSafeStar(cellPx, 12f, 6f, onJewel = false)
    drawSafeStar(cellPx, 13f, 8f, onJewel = true)  // Yellow start
    drawSafeStar(cellPx, 8f, 12f, onJewel = false)
    drawSafeStar(cellPx, 6f, 13f, onJewel = true)  // Blue start
    drawSafeStar(cellPx, 2f, 8f, onJewel = false)

    // Crisp outer edge of the inlaid surface.
    drawRect(
        color = Ink.copy(alpha = 0.40f),
        topLeft = Offset(1f, 1f),
        size = Size(size.width - 2f, size.height - 2f),
        style = Stroke(width = 2f)
    )
}

/** One beveled cell: lit top/left, shaded bottom/right, fine grout line. */
private fun DrawScope.drawBeveledCell(cellPx: Float, col: Int, row: Int, brush: Brush) {
    val x = cellPx * col
    val y = cellPx * row
    drawRect(brush, Offset(x, y), Size(cellPx, cellPx))
    drawLine(Color.White.copy(alpha = 0.65f), Offset(x + 1f, y + 1.5f), Offset(x + cellPx - 1f, y + 1.5f), strokeWidth = 2.4f)
    drawLine(Color.White.copy(alpha = 0.40f), Offset(x + 1.5f, y + 1f), Offset(x + 1.5f, y + cellPx - 1f), strokeWidth = 2.4f)
    drawLine(Color.Black.copy(alpha = 0.20f), Offset(x + 1f, y + cellPx - 1.5f), Offset(x + cellPx - 1f, y + cellPx - 1.5f), strokeWidth = 2.4f)
    drawLine(Color.Black.copy(alpha = 0.13f), Offset(x + cellPx - 1.5f, y + 1f), Offset(x + cellPx - 1.5f, y + cellPx - 1f), strokeWidth = 2.4f)
    drawRect(
        color = BoardGridLine,
        topLeft = Offset(x, y),
        size = Size(cellPx, cellPx),
        style = Stroke(width = 1.2f)
    )
}

private fun DrawScope.drawIvoryCell(cellPx: Float, col: Int, row: Int) {
    val base = if ((col + row) % 2 == 0) Ivory else Color(0xFFF6E5BE)
    drawBeveledCell(
        cellPx, col, row,
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), base),
            startY = cellPx * row,
            endY = cellPx * (row + 1)
        )
    )
}

private fun DrawScope.drawJewelCell(cellPx: Float, col: Int, row: Int, color: PlayerColor) {
    val palette = paletteFor(color)
    drawBeveledCell(
        cellPx, col, row,
        Brush.verticalGradient(
            colors = listOf(palette.light, palette.main, palette.main, palette.dark),
            startY = cellPx * row,
            endY = cellPx * (row + 1)
        )
    )
}

private fun DrawScope.drawCornerHome(cellPx: Float, col: Float, row: Float, color: PlayerColor) {
    val palette = paletteFor(color)
    val x = cellPx * col
    val y = cellPx * row
    val baseSize = cellPx * 6f

    // Jewel field with a faint diamond pattern.
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(palette.main, palette.dark),
            start = Offset(x, y),
            end = Offset(x + baseSize, y + baseSize)
        ),
        topLeft = Offset(x, y),
        size = Size(baseSize, baseSize)
    )
    val clip = Path().apply { addRect(Rect(Offset(x, y), Size(baseSize, baseSize))) }
    clipPath(clip) {
        val step = cellPx * 0.75f
        val pattern = Color.White.copy(alpha = 0.09f)
        var d = -baseSize
        while (d < baseSize) {
            drawLine(pattern, Offset(x + d, y), Offset(x + d + baseSize, y + baseSize), strokeWidth = 1.6f)
            drawLine(pattern, Offset(x + d + baseSize, y), Offset(x + d, y + baseSize), strokeWidth = 1.6f)
            d += step
        }
        // Lamp light from the board centre side.
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(x + baseSize / 2f, y + baseSize / 2f),
                radius = baseSize * 0.72f
            ),
            topLeft = Offset(x, y),
            size = Size(baseSize, baseSize)
        )
    }
    // Brass pinstripe and grout edge.
    drawRect(
        color = Brass.copy(alpha = 0.80f),
        topLeft = Offset(x + cellPx * 0.16f, y + cellPx * 0.16f),
        size = Size(baseSize - cellPx * 0.32f, baseSize - cellPx * 0.32f),
        style = Stroke(width = 2f)
    )
    drawRect(
        color = Ink.copy(alpha = 0.35f),
        topLeft = Offset(x, y),
        size = Size(baseSize, baseSize),
        style = Stroke(width = 1.6f)
    )

    // Cream inset platform.
    val platformLeft = cellPx * (col + 1f)
    val platformTop = cellPx * (row + 1f)
    val platformSize = cellPx * 4f
    val corner = CornerRadius(cellPx * 0.38f, cellPx * 0.38f)
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.38f),
        topLeft = Offset(platformLeft, platformTop + cellPx * 0.09f),
        size = Size(platformSize, platformSize),
        cornerRadius = corner
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White, Ivory, Cream),
            startY = platformTop, endY = platformTop + platformSize
        ),
        topLeft = Offset(platformLeft, platformTop),
        size = Size(platformSize, platformSize),
        cornerRadius = corner
    )
    drawRoundRect(
        color = Brass,
        topLeft = Offset(platformLeft, platformTop),
        size = Size(platformSize, platformSize),
        cornerRadius = corner,
        style = Stroke(width = 3f)
    )
    drawRoundRect(
        color = palette.main.copy(alpha = 0.45f),
        topLeft = Offset(platformLeft + cellPx * 0.13f, platformTop + cellPx * 0.13f),
        size = Size(platformSize - cellPx * 0.26f, platformSize - cellPx * 0.26f),
        cornerRadius = CornerRadius(cellPx * 0.30f, cellPx * 0.30f),
        style = Stroke(width = 1.8f)
    )

    // Sunken sockets, centred exactly where the base pawns stand.
    val socketRadius = cellPx * 0.60f
    val socketCenters = listOf(
        Offset(cellPx * (col + 1.8f), cellPx * (row + 1.8f)),
        Offset(cellPx * (col + 3.8f), cellPx * (row + 1.8f)),
        Offset(cellPx * (col + 1.8f), cellPx * (row + 3.8f)),
        Offset(cellPx * (col + 3.8f), cellPx * (row + 3.8f))
    )
    socketCenters.forEach { center ->
        drawCircle(Color.Black.copy(alpha = 0.28f), socketRadius + 2.5f, Offset(center.x, center.y + 2f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.main.copy(alpha = 0.42f), palette.main.copy(alpha = 0.16f), Cream),
                center = center,
                radius = socketRadius
            ),
            radius = socketRadius,
            center = center
        )
        drawCircle(palette.main, socketRadius, center, style = Stroke(width = 3.5f))
        drawCircle(Brass.copy(alpha = 0.85f), socketRadius * 0.90f, center, style = Stroke(width = 1.6f))
        // Light catching the bottom lip of the socket.
        drawArc(
            color = Color.White.copy(alpha = 0.8f),
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(center.x - socketRadius * 0.82f, center.y - socketRadius * 0.82f),
            size = Size(socketRadius * 1.64f, socketRadius * 1.64f),
            style = Stroke(width = 2.4f)
        )
    }
}

private fun DrawScope.drawCentre(cellPx: Float) {
    val left = cellPx * 6
    val right = cellPx * 9
    val top = cellPx * 6
    val bottom = cellPx * 9
    val midX = cellPx * 7.5f
    val midY = cellPx * 7.5f

    fun triangle(a: Offset, b: Offset, color: PlayerColor) {
        val palette = paletteFor(color)
        val path = Path().apply {
            moveTo(a.x, a.y)
            lineTo(b.x, b.y)
            lineTo(midX, midY)
            close()
        }
        drawPath(
            path,
            Brush.linearGradient(
                colors = listOf(palette.light, palette.main, palette.dark),
                start = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f),
                end = Offset(midX, midY)
            )
        )
    }

    triangle(Offset(left, top), Offset(left, bottom), PlayerColor.RED)
    triangle(Offset(left, top), Offset(right, top), PlayerColor.GREEN)
    triangle(Offset(right, top), Offset(right, bottom), PlayerColor.YELLOW)
    triangle(Offset(left, bottom), Offset(right, bottom), PlayerColor.BLUE)

    // Ivory seams between the triangles.
    listOf(Offset(left, top), Offset(right, top), Offset(right, bottom), Offset(left, bottom))
        .forEach { corner ->
            drawLine(Ivory, corner, Offset(midX, midY), strokeWidth = 3.5f)
        }
    drawRect(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
        topLeft = Offset(left, top),
        size = Size(right - left, bottom - top),
        style = Stroke(width = 4.5f)
    )

    // Brass medallion with a felt heart and star.
    val center = Offset(midX, midY)
    val radius = cellPx * 0.54f
    drawCircle(Color.Black.copy(alpha = 0.38f), radius, Offset(midX, midY + 3f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BrassLight, Brass, BrassDark),
            center = Offset(midX - radius * 0.35f, midY - radius * 0.4f),
            radius = radius * 1.8f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(FeltCenter, FeltEdge),
            center = center,
            radius = radius * 0.82f
        ),
        radius = radius * 0.82f,
        center = center
    )
    drawMiniStar(midX, midY, radius * 0.62f, radius * 0.27f, BrassLight)
    drawCircle(LudoRed, radius * 0.13f, center)
}

/**
 * Direction triangle for a colour: red runs right, green down, yellow
 * left, blue up - the way pawns actually leave each start and turn home.
 */
private fun DrawScope.drawDirectionMark(
    cellPx: Float,
    col: Float,
    row: Float,
    color: PlayerColor,
    markColor: Color,
    scale: Float
) {
    val centerX = cellPx * col + cellPx / 2f
    val centerY = cellPx * row + cellPx / 2f
    val s = cellPx * scale
    val path = Path()
    when (color) {
        PlayerColor.RED -> {
            path.moveTo(centerX - s * 0.7f, centerY - s)
            path.lineTo(centerX + s, centerY)
            path.lineTo(centerX - s * 0.7f, centerY + s)
        }
        PlayerColor.GREEN -> {
            path.moveTo(centerX - s, centerY - s * 0.7f)
            path.lineTo(centerX, centerY + s)
            path.lineTo(centerX + s, centerY - s * 0.7f)
        }
        PlayerColor.YELLOW -> {
            path.moveTo(centerX + s * 0.7f, centerY - s)
            path.lineTo(centerX - s, centerY)
            path.lineTo(centerX + s * 0.7f, centerY + s)
        }
        PlayerColor.BLUE -> {
            path.moveTo(centerX - s, centerY + s * 0.7f)
            path.lineTo(centerX, centerY - s)
            path.lineTo(centerX + s, centerY + s * 0.7f)
        }
    }
    path.close()
    drawPath(path, markColor)
}

private fun DrawScope.drawSafeStar(cellPx: Float, col: Float, row: Float, onJewel: Boolean) {
    val centerX = cellPx * col + cellPx / 2f
    val centerY = cellPx * row + cellPx / 2f
    val outer = cellPx * 0.34f
    val inner = cellPx * 0.15f
    drawMiniStar(centerX + 2f, centerY + 2.5f, outer, inner, Color.Black.copy(alpha = 0.32f))
    val path = starPath(centerX, centerY, outer, inner)
    drawPath(
        path,
        Brush.verticalGradient(
            listOf(BrassLight, Brass, BrassDark),
            startY = centerY - outer, endY = centerY + outer
        )
    )
    drawPath(
        path,
        if (onJewel) Ivory else BrassDark,
        style = Stroke(width = 2.2f)
    )
    drawCircle(if (onJewel) Ivory else LudoRed, cellPx * 0.055f, Offset(centerX, centerY))
}
