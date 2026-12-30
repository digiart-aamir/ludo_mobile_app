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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.components.ConfirmExitDialog
import com.example.ludomobileapp.ui.components.DiceView
import com.example.ludomobileapp.ui.components.LudoBoard
import com.example.ludomobileapp.ui.components.PlayerScoreCard
import com.example.ludomobileapp.ui.components.PlayerSpeechBubble
import com.example.ludomobileapp.ui.components.QuickChatDialog
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.components.RulesDialog
import com.example.ludomobileapp.ui.components.SettingsDialog
import com.example.ludomobileapp.ui.components.VictoryDialog
import com.example.ludomobileapp.ui.components.WoodPanel
import com.example.ludomobileapp.ui.components.drawBrassStud
import com.example.ludomobileapp.ui.theme.*

/**
 * The match on the felt: walnut top rail with brass buttons, cream status
 * plaque, player pills at their board corners, the framed board taking
 * all the room left, and the dice in its tray underneath.
 */
@Composable
fun GameScreen(
    gameState: GameState,
    onRollDice: () -> Unit,
    onTokenClick: (tokenId: Int) -> Unit,
    onResetGame: () -> Unit,
    onBackToHome: () -> Unit,
    isOnline: Boolean = false,
    myColor: PlayerColor? = null,
    soundEnabled: Boolean = true,
    musicEnabled: Boolean = true,
    vibrationEnabled: Boolean = true,
    selectedTheme: String = "Royal Felt",
    activeTaunt: String? = null,
    onToggleSound: (Boolean) -> Unit = {},
    onToggleMusic: (Boolean) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onSelectTheme: (String) -> Unit = {},
    onSendTaunt: (String) -> Unit = {}
) {
    val currentPlayer = gameState.currentPlayer
    val isMyTurn = !isOnline || (myColor != null && currentPlayer?.color == myColor)
    val isHumanTurn = currentPlayer != null && !currentPlayer.isBot && isMyTurn
    val canRoll = isHumanTurn && gameState.gameStatus == GameStatus.PLAYING &&
        !gameState.hasRolled && !gameState.isRolling

    var showExitDialog by remember { mutableStateOf(false) }
    var showRestartDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }

    val displayStatus = gameState.statusMessage
        .filterNot { it.isHighSurrogate() || it.isLowSurrogate() }
        .replace("  ", " ")
        .trim()

    RoyalFeltBackground {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            // Walnut top rail.
            WoodPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(10.dp, RoundedCornerShape(18.dp)),
                corner = 18.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .border(1.5.dp, Brass.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)
                ) {
                    BrassRoundButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to home",
                        onClick = { showExitDialog = true }
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    BrassRoundButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings",
                        onClick = { showSettingsDialog = true }
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    BrassRoundButton(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Rules",
                        onClick = { showRulesDialog = true }
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "LUDO CLUB",
                            style = TextStyle(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 2.sp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White, Ivory, BrassLight, Brass)
                                ),
                                shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 2f), 2f)
                            )
                        )
                        Text(
                            text = if (gameState.roomCode != null) {
                                "ROOM ${gameState.roomCode}"
                            } else {
                                "THE ROYAL TABLE"
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = BrassLight.copy(alpha = 0.9f)
                        )
                    }

                    BrassRoundButton(
                        icon = Icons.Default.QuestionAnswer,
                        contentDescription = "Quick Chat",
                        onClick = { showChatDialog = true }
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    BrassRoundButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = "Restart match",
                        onClick = { showRestartDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Cream status plaque, pinned with brass studs.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .heightIn(min = 38.dp)
                    .shadow(5.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Ivory, Cream)))
                    .border(1.5.dp, Brass, RoundedCornerShape(14.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(10.dp)
                ) { drawBrassStud(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f) }
                Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(10.dp)
                ) { drawBrassStud(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f) }
                Text(
                    text = displayStatus,
                    color = Ink,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp)
                )
            }

            if (isOnline && gameState.gameStatus == GameStatus.PLAYING) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isMyTurn) {
                        "YOUR TURN"
                    } else {
                        "WAITING FOR ${currentPlayer?.name?.uppercase() ?: "PLAYER"}..."
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = if (isMyTurn) BrassLight else Cream.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Top corners: red and green.
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                PlayerSlot(
                    player = gameState.players.firstOrNull { it.color == PlayerColor.RED },
                    isActive = currentPlayer?.color == PlayerColor.RED,
                    activeTaunt = if (currentPlayer?.color == PlayerColor.RED) activeTaunt else null,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                PlayerSlot(
                    player = gameState.players.firstOrNull { it.color == PlayerColor.GREEN },
                    isActive = currentPlayer?.color == PlayerColor.GREEN,
                    activeTaunt = if (currentPlayer?.color == PlayerColor.GREEN) activeTaunt else null,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LudoBoard(
                gameState = gameState,
                onTokenClick = onTokenClick,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom corners: blue and yellow.
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                PlayerSlot(
                    player = gameState.players.firstOrNull { it.color == PlayerColor.BLUE },
                    isActive = currentPlayer?.color == PlayerColor.BLUE,
                    activeTaunt = if (currentPlayer?.color == PlayerColor.BLUE) activeTaunt else null,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                PlayerSlot(
                    player = gameState.players.firstOrNull { it.color == PlayerColor.YELLOW },
                    isActive = currentPlayer?.color == PlayerColor.YELLOW,
                    activeTaunt = if (currentPlayer?.color == PlayerColor.YELLOW) activeTaunt else null,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            DiceView(
                diceValue = gameState.diceValue,
                isRolling = gameState.isRolling,
                enabled = canRoll,
                playerColor = currentPlayer?.color,
                onRollClick = onRollDice
            )

            Spacer(modifier = Modifier.height(2.dp))
        }

        // Dialog Overlays
        if (showExitDialog) {
            ConfirmExitDialog(
                title = "EXIT MATCH?",
                message = "Are you sure you want to leave the table? Your match progress will be lost.",
                confirmText = "LEAVE MATCH",
                cancelText = "CONTINUE PLAYING",
                onConfirm = {
                    showExitDialog = false
                    onBackToHome()
                },
                onDismiss = { showExitDialog = false }
            )
        }

        if (showRestartDialog) {
            ConfirmExitDialog(
                title = "RESTART MATCH?",
                message = "Are you sure you want to restart this match from the beginning?",
                confirmText = "RESTART",
                cancelText = "CONTINUE MATCH",
                onConfirm = {
                    showRestartDialog = false
                    onResetGame()
                },
                onDismiss = { showRestartDialog = false }
            )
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

        if (showChatDialog) {
            QuickChatDialog(
                onSendTaunt = onSendTaunt,
                onDismiss = { showChatDialog = false }
            )
        }

        if (gameState.winner != null) {
            VictoryDialog(
                winner = gameState.winner,
                onPlayAgain = onResetGame,
                onMainMenu = onBackToHome
            )
        }
    }
}

@Composable
private fun PlayerSlot(
    player: Player?,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    activeTaunt: String? = null
) {
    if (player == null) {
        Spacer(modifier = modifier)
    } else {
        Box(modifier = modifier) {
            PlayerScoreCard(player = player, isActive = isActive, modifier = Modifier.fillMaxWidth())
            PlayerSpeechBubble(
                message = activeTaunt,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
            )
        }
    }
}

/** Brass coin button in the top rail; touch target 40dp. */
@Composable
private fun BrassRoundButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(BrassLight, Brass, BrassDark)))
                .border(1.5.dp, BrassDark, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Ink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
