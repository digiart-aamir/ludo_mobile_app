package com.example.ludomobileapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.components.GameButton
import com.example.ludomobileapp.ui.components.LudoGotiGraphic
import com.example.ludomobileapp.ui.components.LudoLogo
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.components.WoodPanel
import com.example.ludomobileapp.ui.components.drawWalnut
import com.example.ludomobileapp.ui.components.paletteFor
import com.example.ludomobileapp.ui.theme.*

/**
 * Dedicated setup screen for "Play vs Computer" and "Pass & Play" modes.
 */
@Composable
fun LocalSetupScreen(
    gameMode: GameMode,
    onStartGame: (mode: GameMode, playerCount: Int, botCount: Int, playerNames: List<String>) -> Unit,
    onBack: () -> Unit
) {
    var playerCount by remember { mutableIntStateOf(4) }
    var names by remember { mutableStateOf(listOf("Player 1", "Player 2", "Player 3", "Player 4")) }

    val isVsBot = gameMode == GameMode.VS_BOT

    val seatColors = when (playerCount) {
        2 -> listOf(PlayerColor.RED, PlayerColor.YELLOW)
        3 -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
        else -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE)
    }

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
                // Top Header Row with Back Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .shadow(4.dp, CircleShape)
                            .background(Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)))
                            .border(1.5.dp, BrassDark, CircleShape)
                            .clickable(role = Role.Button, onClick = onBack)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Ink,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    LudoLogo(titleSize = 36.sp, showTagline = false)
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.size(44.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mode Title Plaque
                Text(
                    text = if (isVsBot) "VS COMPUTER SETUP" else "PASS & PLAY SETUP",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = BrassLight
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Setup Panel
                WoodPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(24.dp)),
                    corner = 24.dp
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(Ivory, Cream)))
                            .border(1.5.dp, Brass, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            SectionLabel("NUMBER OF PLAYERS")
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(2, 3, 4).forEach { count ->
                                    PlayerCountChip(
                                        count = count,
                                        isSelected = playerCount == count,
                                        onClick = { playerCount = count },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            SectionLabel(if (isVsBot) "YOUR NAME" else "PLAYER NAMES")
                            Spacer(modifier = Modifier.height(8.dp))

                            val humanCount = if (isVsBot) 1 else playerCount
                            for (i in 0 until humanCount) {
                                OutlinedTextField(
                                    value = names[i],
                                    onValueChange = { v ->
                                        names = names.toMutableList().also { it[i] = v.take(16) }
                                    },
                                    label = {
                                        Text(if (humanCount == 1) "Your Name" else "Player ${i + 1} Name")
                                    },
                                    leadingIcon = {
                                        LudoGotiGraphic(
                                            color = seatColors[i],
                                            modifier = Modifier.size(30.dp)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Ink,
                                        unfocusedTextColor = Ink,
                                        focusedContainerColor = Ivory,
                                        unfocusedContainerColor = Ivory.copy(alpha = 0.75f),
                                        focusedBorderColor = BrassDark,
                                        unfocusedBorderColor = BrassDark.copy(alpha = 0.55f),
                                        focusedLabelColor = BrassDark,
                                        unfocusedLabelColor = Ink.copy(alpha = 0.65f),
                                        cursorColor = LudoRed
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                GameButton(
                    text = "START MATCH",
                    onClick = {
                        val botCount = if (isVsBot) playerCount - 1 else 0
                        val finalNames = (0 until playerCount).map { i ->
                            when {
                                isVsBot && i > 0 -> "Bot ${i + 1}"
                                else -> names[i].ifBlank { "Player ${i + 1}" }
                            }
                        }
                        onStartGame(gameMode, playerCount, botCount, finalNames)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    buttonHeight = 64.dp,
                    fontSize = 19.sp
                )

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            color = BrassDark
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(Modifier.weight(1f).height(1.5.dp).background(Brass.copy(alpha = 0.65f)))
    }
}

@Composable
private fun PlayerCountChip(
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seats = when (count) {
        2 -> listOf(PlayerColor.RED, PlayerColor.YELLOW)
        3 -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
        else -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE)
    }
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(62.dp)
            .shadow(if (isSelected) 7.dp else 3.dp, shape)
            .clip(shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawWalnut(Offset.Zero, size, 14.dp.toPx())
            if (!isSelected) {
                drawRect(Color.Black.copy(alpha = 0.28f), size = size)
            }
            val rim = if (isSelected) 3.dp.toPx() else 1.5.dp.toPx()
            drawRoundRect(
                color = if (isSelected) Brass else BrassDark.copy(alpha = 0.7f),
                topLeft = Offset(rim / 2f, rim / 2f),
                size = Size(size.width - rim, size.height - rim),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = rim)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$count",
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) BrassLight else Cream.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                seats.forEach { seat ->
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(paletteFor(seat).main)
                            .border(1.dp, Ivory, CircleShape)
                    )
                }
            }
        }
    }
}
