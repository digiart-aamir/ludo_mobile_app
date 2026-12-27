package com.example.ludomobileapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.online.OnlineUiState
import com.example.ludomobileapp.online.SEAT_COLORS
import com.example.ludomobileapp.ui.components.GameButton
import com.example.ludomobileapp.ui.components.LudoGotiGraphic
import com.example.ludomobileapp.ui.components.LudoLogo
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.components.WoodPanel
import com.example.ludomobileapp.ui.theme.*

/**
 * Online lobby on the same royal table: big room code to share, the four
 * seats filling up live, and the host's start button once 2+ players sit.
 */
@Composable
fun OnlineLobbyScreen(
    onlineState: OnlineUiState,
    onStartGame: () -> Unit,
    onLeave: () -> Unit
) {
    RoyalFeltBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                LudoLogo(titleSize = 44.sp, showTagline = false)
                Spacer(modifier = Modifier.height(18.dp))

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
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = "ROOM CODE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.5.sp,
                                color = BrassDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = onlineState.roomCode ?: "------",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 6.sp,
                                color = Ink
                            )
                            Text(
                                text = "Share this code with your friends. " +
                                    "They tap Online Room, then Join Room.",
                                fontSize = 12.5.sp,
                                color = Ink.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            for (seat in 0..3) {
                                val player = onlineState.players.firstOrNull { it.seat == seat }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (player != null) Ivory
                                            else Cream.copy(alpha = 0.55f)
                                        )
                                        .border(
                                            1.5.dp,
                                            if (player != null) Brass
                                            else BrassDark.copy(alpha = 0.35f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    LudoGotiGraphic(
                                        color = SEAT_COLORS[seat],
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.size(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = player?.name ?: "Waiting for player...",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (player != null) Ink
                                            else Ink.copy(alpha = 0.55f)
                                        )
                                        Text(
                                            text = SEAT_COLORS[seat].name.lowercase()
                                                .replaceFirstChar { it.uppercase() } +
                                                when {
                                                    player == null -> " seat"
                                                    player.isHost -> " - Host"
                                                    else -> ""
                                                } +
                                                if (player?.playerId == onlineState.myPlayerId) {
                                                    " - You"
                                                } else {
                                                    ""
                                                },
                                            fontSize = 12.sp,
                                            color = Ink.copy(alpha = 0.65f)
                                        )
                                    }
                                    if (player != null) {
                                        Text(
                                            text = "JOINED",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.5.sp,
                                            color = LudoGreenDark
                                        )
                                    }
                                }
                            }

                            onlineState.errorMessage?.let { message ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = message,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LudoRedDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (onlineState.isHost) {
                    val enough = onlineState.players.size >= 2
                    GameButton(
                        text = if (enough) {
                            "START MATCH (${onlineState.players.size} PLAYERS)"
                        } else {
                            "WAITING FOR PLAYERS..."
                        },
                        onClick = { if (enough) onStartGame() },
                        modifier = Modifier.fillMaxWidth(),
                        buttonHeight = 62.dp,
                        fontSize = 17.sp
                    )
                } else {
                    Text(
                        text = "Waiting for the host to start the match...",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cream,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                GameButton(
                    text = "LEAVE ROOM",
                    onClick = onLeave,
                    modifier = Modifier.fillMaxWidth(),
                    face = LudoRed,
                    edge = LudoRedDark,
                    highlight = LudoRedLight,
                    buttonHeight = 54.dp,
                    fontSize = 15.sp
                )
            }
        }
    }
}
