package com.example.ludomobileapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.ui.components.DiceView
import com.example.ludomobileapp.ui.components.LudoBoard
import com.example.ludomobileapp.ui.components.PlayerScoreCard
import com.example.ludomobileapp.ui.components.VictoryDialog
import com.example.ludomobileapp.ui.theme.LudoBlue

@Composable
fun GameScreen(
    gameState: GameState,
    onRollDice: () -> Unit,
    onTokenClick: (tokenId: Int) -> Unit,
    onResetGame: () -> Unit,
    onBackToHome: () -> Unit
) {
    val currentPlayer = gameState.currentPlayer
    val isHumanTurn = currentPlayer != null && !currentPlayer.isBot
    val canRoll = isHumanTurn && !gameState.hasRolled && !gameState.isRolling

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Header Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBackToHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "LUDO CLUB",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    if (gameState.roomCode != null) {
                        Text(
                            text = "ROOM: ${gameState.roomCode}",
                            fontSize = 11.sp,
                            color = LudoBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(onClick = onResetGame) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Status Message Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = gameState.statusMessage,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Top Players (Red & Green)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                gameState.players.getOrNull(0)?.let { p0 ->
                    PlayerScoreCard(
                        player = p0,
                        isActive = gameState.currentPlayerIndex == 0,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                gameState.players.getOrNull(1)?.let { p1 ->
                    PlayerScoreCard(
                        player = p1,
                        isActive = gameState.currentPlayerIndex == 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ludo Board
            LudoBoard(
                gameState = gameState,
                onTokenClick = onTokenClick,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Players (Blue & Yellow)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                gameState.players.getOrNull(3)?.let { p3 ->
                    PlayerScoreCard(
                        player = p3,
                        isActive = gameState.currentPlayerIndex == 3,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                gameState.players.getOrNull(2)?.let { p2 ->
                    PlayerScoreCard(
                        player = p2,
                        isActive = gameState.currentPlayerIndex == 2,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dice Action View
            DiceView(
                diceValue = gameState.diceValue,
                isRolling = gameState.isRolling,
                enabled = canRoll,
                playerColor = currentPlayer?.color,
                onRollClick = onRollDice
            )

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Victory Dialog Popup
        if (gameState.winner != null) {
            VictoryDialog(
                winner = gameState.winner,
                onPlayAgain = onResetGame,
                onMainMenu = onBackToHome
            )
        }
    }
}
