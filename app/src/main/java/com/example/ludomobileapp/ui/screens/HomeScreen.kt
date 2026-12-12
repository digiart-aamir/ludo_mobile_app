package com.example.ludomobileapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.ui.theme.BaseCardBackground
import com.example.ludomobileapp.ui.theme.LudoBlue
import com.example.ludomobileapp.ui.theme.LudoGreen
import com.example.ludomobileapp.ui.theme.LudoRed
import com.example.ludomobileapp.ui.theme.LudoYellow

@Composable
fun HomeScreen(
    onStartGame: (mode: GameMode, playerCount: Int, botCount: Int, playerNames: List<String>) -> Unit,
    onOpenOnlineLobby: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(GameMode.VS_BOT) }
    var playerCount by remember { mutableIntStateOf(4) }
    var playerName by remember { mutableStateOf("Player 1") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BaseCardBackground, Color(0xFF0F172A))
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // App Title Banner
            Text(
                text = "🎲 LUDO CLUB 🎲",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Ultimate Ludo Multiplayer Experience",
                fontSize = 14.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Mode Selector
            Text(
                text = "SELECT GAME MODE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(12.dp))

            GameModeCard(
                title = "Play vs Computer",
                description = "Single player vs smart AI bots",
                icon = "🤖",
                isSelected = selectedMode == GameMode.VS_BOT,
                onClick = { selectedMode = GameMode.VS_BOT }
            )

            Spacer(modifier = Modifier.height(10.dp))

            GameModeCard(
                title = "Pass & Play",
                description = "2 to 4 players on same device",
                icon = "👥",
                isSelected = selectedMode == GameMode.PASS_AND_PLAY,
                onClick = { selectedMode = GameMode.PASS_AND_PLAY }
            )

            Spacer(modifier = Modifier.height(10.dp))

            GameModeCard(
                title = "Online Room",
                description = "Play with friends using 6-digit room code",
                icon = "🌐",
                isSelected = selectedMode == GameMode.ONLINE_ROOM,
                onClick = { selectedMode = GameMode.ONLINE_ROOM }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedMode != GameMode.ONLINE_ROOM) {
                // Player Count Options
                Text(
                    text = "NUMBER OF PLAYERS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(2, 3, 4).forEach { count ->
                        val isSel = playerCount == count
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) LudoBlue else Color(0xFF1E293B))
                                .clickable { playerCount = count }
                        ) {
                            Text(
                                text = "$count Players",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("Your Name", color = Color.LightGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = LudoBlue,
                        unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        val botCount = if (selectedMode == GameMode.VS_BOT) playerCount - 1 else 0
                        val names = mutableListOf(playerName.ifBlank { "Player 1" })
                        for (i in 2..playerCount) {
                            if (selectedMode == GameMode.VS_BOT) {
                                names.add("Bot $i")
                            } else {
                                names.add("Player $i")
                            }
                        }
                        onStartGame(selectedMode, playerCount, botCount, names)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LudoGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                ) {
                    Text("START MATCH", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            } else {
                Button(
                    onClick = onOpenOnlineLobby,
                    colors = ButtonDefaults.buttonColors(containerColor = LudoBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                ) {
                    Text("CREATE / JOIN ONLINE ROOM", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun GameModeCard(
    title: String,
    description: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF0F172A)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) LudoBlue else Color(0xFF334155),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = description, fontSize = 12.sp, color = Color.LightGray)
            }
        }
    }
}
