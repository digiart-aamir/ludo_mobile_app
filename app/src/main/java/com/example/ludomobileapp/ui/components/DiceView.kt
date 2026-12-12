package com.example.ludomobileapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.LudoBlue
import com.example.ludomobileapp.ui.theme.LudoGreen
import com.example.ludomobileapp.ui.theme.LudoRed
import com.example.ludomobileapp.ui.theme.LudoYellow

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

    LaunchedEffect(isRolling) {
        if (isRolling) {
            scaleAnim.animateTo(1.25f, tween(150))
            rotationAnim.animateTo(
                targetValue = rotationAnim.value + 720f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
            scaleAnim.animateTo(1.0f, tween(150))
        }
    }

    val accentColor = when (playerColor) {
        PlayerColor.RED -> LudoRed
        PlayerColor.GREEN -> LudoGreen
        PlayerColor.YELLOW -> LudoYellow
        PlayerColor.BLUE -> LudoBlue
        else -> LudoBlue
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(80.dp)
                .scale(scaleAnim.value)
                .rotate(rotationAnim.value)
                .shadow(14.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFF1F5F9),
                            Color(0xFFE2E8F0)
                        )
                    )
                )
                .border(3.5.dp, if (enabled) accentColor else Color(0xFF94A3B8), RoundedCornerShape(20.dp))
                .clickable(enabled = enabled && !isRolling) { onRollClick() }
        ) {
            val valueToShow = if (isRolling) (1..6).random() else (diceValue ?: 6)

            Canvas(modifier = Modifier.size(56.dp)) {
                val dotRadius = size.width * 0.1f
                val dotColor = Color(0xFF0F172A)
                val c = size.width / 2f
                val l = size.width * 0.26f
                val r = size.width * 0.74f
                val t = size.height * 0.26f
                val b = size.height * 0.74f

                val drawPip: (Offset) -> Unit = { pos ->
                    // Inset shadow
                    drawCircle(Color.Black.copy(alpha = 0.25f), dotRadius + 1.5f, pos)
                    // Main pip dot
                    drawCircle(dotColor, dotRadius, pos)
                    // Specular dot highlight
                    drawCircle(Color.White.copy(alpha = 0.6f), dotRadius * 0.3f, Offset(pos.x - dotRadius * 0.3f, pos.y - dotRadius * 0.3f))
                }

                when (valueToShow) {
                    1 -> drawPip(Offset(c, c))
                    2 -> {
                        drawPip(Offset(l, t))
                        drawPip(Offset(r, b))
                    }
                    3 -> {
                        drawPip(Offset(l, t))
                        drawPip(Offset(c, c))
                        drawPip(Offset(r, b))
                    }
                    4 -> {
                        drawPip(Offset(l, t))
                        drawPip(Offset(r, t))
                        drawPip(Offset(l, b))
                        drawPip(Offset(r, b))
                    }
                    5 -> {
                        drawPip(Offset(l, t))
                        drawPip(Offset(r, t))
                        drawPip(Offset(c, c))
                        drawPip(Offset(l, b))
                        drawPip(Offset(r, b))
                    }
                    6 -> {
                        drawPip(Offset(l, t))
                        drawPip(Offset(r, t))
                        drawPip(Offset(l, c))
                        drawPip(Offset(r, c))
                        drawPip(Offset(l, b))
                        drawPip(Offset(r, b))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (enabled) "ROLL DICE!" else if (isRolling) "ROLLING..." else "DICE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = if (enabled) accentColor else Color.Gray,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
