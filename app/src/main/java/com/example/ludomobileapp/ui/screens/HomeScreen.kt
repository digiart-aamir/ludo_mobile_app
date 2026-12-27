package com.example.ludomobileapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.components.LudoLogo
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.components.RulesDialog
import com.example.ludomobileapp.ui.components.SettingsDialog
import com.example.ludomobileapp.ui.components.drawLudoGotiIn
import com.example.ludomobileapp.ui.theme.*

/**
 * Main Menu Home Screen: clean selection of game modes.
 * Tapping a mode navigates to its dedicated setup screen.
 */
@Composable
fun HomeScreen(
    soundEnabled: Boolean = true,
    musicEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    selectedTheme: String = "Royal Felt",
    onToggleSound: (Boolean) -> Unit = {},
    onToggleMusic: (Boolean) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onSelectTheme: (String) -> Unit = {},
    onSelectVsBot: () -> Unit,
    onSelectPassAndPlay: () -> Unit,
    onSelectOnlineRoom: () -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }

    RoyalFeltBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                // Top Header Row with Settings & Rules Icons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .shadow(4.dp, CircleShape)
                            .background(Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)))
                            .border(1.5.dp, BrassDark, CircleShape)
                            .clickable(role = Role.Button, onClick = { showSettingsDialog = true })
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .shadow(4.dp, CircleShape)
                            .background(Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)))
                            .border(1.5.dp, BrassDark, CircleShape)
                            .clickable(role = Role.Button, onClick = { showRulesDialog = true })
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = "Rules",
                            tint = Ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LudoLogo(titleSize = 58.sp)

                Spacer(modifier = Modifier.height(30.dp))

                ModePlaque(
                    title = "Play vs Computer",
                    description = "Single player vs smart AI bots",
                    art = ModeArt.COMPUTER,
                    onClick = onSelectVsBot
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModePlaque(
                    title = "Pass & Play",
                    description = "2 to 4 players on same device",
                    art = ModeArt.PASS_AND_PLAY,
                    onClick = onSelectPassAndPlay
                )

                Spacer(modifier = Modifier.height(16.dp))

                ModePlaque(
                    title = "Online Room",
                    description = "Create a room or join friends with a 6-character code",
                    art = ModeArt.ONLINE,
                    onClick = onSelectOnlineRoom
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        if (showSettingsDialog) {
            SettingsDialog(
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                vibrationEnabled = vibrationEnabled,
                selectedTheme = selectedTheme,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onToggleVibration = onToggleVibration,
                onSelectTheme = onSelectTheme,
                onDismiss = { showSettingsDialog = false }
            )
        }

        if (showRulesDialog) {
            RulesDialog(
                onDismiss = { showRulesDialog = false }
            )
        }
    }
}

private enum class ModeArt { COMPUTER, PASS_AND_PLAY, ONLINE }

/** Cream plaque with a brass rim and a drawn medallion. */
@Composable
private fun ModePlaque(
    title: String,
    description: String,
    art: ModeArt,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Ivory, Cream)))
            .border(width = 1.5.dp, color = BrassDark.copy(alpha = 0.65f), shape = shape)
            .selectable(
                selected = false,
                role = Role.RadioButton,
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Canvas(modifier = Modifier.size(66.dp)) { drawModeMedallion(art) }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.3.sp,
                    color = Ink
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ink.copy(alpha = 0.72f)
                )
            }
        }
    }
}

/** Brass-rimmed felt medallion carrying a small drawn illustration. */
private fun DrawScope.drawModeMedallion(art: ModeArt) {
    val w = size.width
    val h = size.height
    val center = Offset(w / 2f, h / 2f)
    val radius = size.minDimension / 2f
    drawCircle(Color.Black.copy(alpha = 0.32f), radius * 0.97f, Offset(center.x, center.y + 3f))
    drawCircle(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)),
        radius = radius,
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(FeltCenter, FeltBase),
            center = Offset(center.x, center.y - radius * 0.3f),
            radius = radius * 1.3f
        ),
        radius = radius * 0.88f,
        center = center
    )
    drawCircle(
        BrassLight.copy(alpha = 0.7f),
        radius = radius * 0.88f,
        center = center,
        style = Stroke(width = 1.6f)
    )

    val clip = Path().apply {
        addOval(
            Rect(
                Offset(center.x - radius * 0.88f, center.y - radius * 0.88f),
                Size(radius * 1.76f, radius * 1.76f)
            )
        )
    }
    clipPath(clip) {
        when (art) {
            ModeArt.COMPUTER -> {
                drawLudoGotiIn(PlayerColor.RED, Offset(w * 0.05f, h * 0.26f), Size(w * 0.38f, h * 0.66f))
                drawRobotHead(w, h)
            }
            ModeArt.PASS_AND_PLAY -> {
                drawLudoGotiIn(PlayerColor.GREEN, Offset(w * 0.21f, h * 0.09f), Size(w * 0.30f, h * 0.58f))
                drawLudoGotiIn(PlayerColor.YELLOW, Offset(w * 0.50f, h * 0.09f), Size(w * 0.30f, h * 0.58f))
                drawLudoGotiIn(PlayerColor.RED, Offset(w * 0.05f, h * 0.28f), Size(w * 0.35f, h * 0.66f))
                drawLudoGotiIn(PlayerColor.BLUE, Offset(w * 0.61f, h * 0.28f), Size(w * 0.35f, h * 0.66f))
            }
            ModeArt.ONLINE -> drawOnlineGlobe(w, h)
        }
    }
}

/** Brass-and-ivory robot head for the computer opponent. */
private fun DrawScope.drawRobotHead(w: Float, h: Float) {
    val headLeft = w * 0.47f
    val headTop = h * 0.32f
    val headW = w * 0.44f
    val headH = h * 0.40f
    val cx = headLeft + headW / 2f
    // Antenna
    drawLine(Brass, Offset(cx, headTop), Offset(cx, h * 0.16f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawCircle(BrassLight, w * 0.05f, Offset(cx, h * 0.14f))
    drawCircle(LudoRed, w * 0.028f, Offset(cx, h * 0.14f))
    // Ear chips
    drawRoundRect(
        color = BrassDark,
        topLeft = Offset(headLeft - w * 0.045f, headTop + headH * 0.34f),
        size = Size(w * 0.06f, headH * 0.34f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = BrassDark,
        topLeft = Offset(headLeft + headW - w * 0.015f, headTop + headH * 0.34f),
        size = Size(w * 0.06f, headH * 0.34f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Head shell and dark face plate
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark), startY = headTop, endY = headTop + headH),
        topLeft = Offset(headLeft, headTop),
        size = Size(headW, headH),
        cornerRadius = CornerRadius(headW * 0.22f, headW * 0.22f)
    )
    drawRoundRect(
        color = FeltEdge,
        topLeft = Offset(headLeft + headW * 0.10f, headTop + headH * 0.14f),
        size = Size(headW * 0.80f, headH * 0.72f),
        cornerRadius = CornerRadius(headW * 0.16f, headW * 0.16f)
    )
    // Glowing eyes and a grille mouth
    listOf(0.34f, 0.66f).forEach { ex ->
        drawCircle(LudoGreenLight.copy(alpha = 0.45f), w * 0.055f, Offset(headLeft + headW * ex, headTop + headH * 0.42f))
        drawCircle(LudoGreenLight, w * 0.033f, Offset(headLeft + headW * ex, headTop + headH * 0.42f))
    }
    for (i in 0..3) {
        val mx = headLeft + headW * (0.38f + i * 0.08f)
        drawLine(
            BrassLight,
            Offset(mx, headTop + headH * 0.66f),
            Offset(mx, headTop + headH * 0.78f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }
    // Neck and shoulders
    drawRect(BrassDark, Offset(cx - w * 0.04f, headTop + headH), Size(w * 0.08f, h * 0.06f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(LudoBlue, LudoBlueDark)),
        topLeft = Offset(headLeft + headW * 0.08f, h * 0.78f),
        size = Size(headW * 0.84f, h * 0.20f),
        cornerRadius = CornerRadius(headW * 0.18f, headW * 0.18f)
    )
}

/** Globe for Online Room mode. */
private fun DrawScope.drawOnlineGlobe(w: Float, h: Float) {
    val center = Offset(w * 0.50f, h * 0.50f)
    val radius = w * 0.36f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(LudoBlueLight, LudoBlue, LudoBlueDark),
            center = Offset(center.x - radius * 0.4f, center.y - radius * 0.4f),
            radius = radius * 1.8f
        ),
        radius = radius,
        center = center
    )
    val globeClip = Path().apply {
        addOval(Rect(Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f)))
    }
    clipPath(globeClip) {
        // Continents
        drawCircle(LudoGreen.copy(alpha = 0.85f), radius * 0.34f, Offset(center.x - radius * 0.45f, center.y - radius * 0.35f))
        drawCircle(LudoGreen.copy(alpha = 0.85f), radius * 0.26f, Offset(center.x - radius * 0.20f, center.y + radius * 0.35f))
        drawCircle(LudoGreen.copy(alpha = 0.85f), radius * 0.38f, Offset(center.x + radius * 0.48f, center.y - radius * 0.18f))
        drawCircle(LudoGreen.copy(alpha = 0.85f), radius * 0.20f, Offset(center.x + radius * 0.55f, center.y + radius * 0.55f))
        // Meridians and parallels
        val line = Ivory.copy(alpha = 0.65f)
        drawOval(
            color = line,
            topLeft = Offset(center.x - radius * 0.45f, center.y - radius),
            size = Size(radius * 0.9f, radius * 2f),
            style = Stroke(width = 1.8f)
        )
        drawLine(line, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), strokeWidth = 1.8f)
        drawLine(
            line,
            Offset(center.x - radius * 0.88f, center.y - radius * 0.5f),
            Offset(center.x + radius * 0.88f, center.y - radius * 0.5f),
            strokeWidth = 1.6f
        )
        drawLine(
            line,
            Offset(center.x - radius * 0.88f, center.y + radius * 0.5f),
            Offset(center.x + radius * 0.88f, center.y + radius * 0.5f),
            strokeWidth = 1.6f
        )
    }
    drawCircle(BrassLight.copy(alpha = 0.85f), radius, center, style = Stroke(width = 2.2f))
}
