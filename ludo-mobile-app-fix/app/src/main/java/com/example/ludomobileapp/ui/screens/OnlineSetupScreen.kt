package com.example.ludomobileapp.ui.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.online.OnlinePhase
import com.example.ludomobileapp.online.OnlineUiState
import com.example.ludomobileapp.ui.components.GameButton
import com.example.ludomobileapp.ui.components.LudoGotiGraphic
import com.example.ludomobileapp.ui.components.LudoLogo
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.components.WoodPanel
import com.example.ludomobileapp.ui.theme.*

/**
 * Dedicated setup screen for Online Rooms (Create Room or Join Room with code).
 */
@Composable
fun OnlineSetupScreen(
    onlineState: OnlineUiState = OnlineUiState(),
    onCreateOnlineRoom: (playerName: String) -> Unit = {},
    onJoinOnlineRoom: (code: String, playerName: String) -> Unit = { _, _ -> },
    onBack: () -> Unit = {}
) {
    var nameInput by remember { mutableStateOf("Player 1") }
    var roomCodeInput by remember { mutableStateOf("") }
    val onlineWorking = onlineState.phase == OnlinePhase.WORKING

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
                    text = "ONLINE ROOM SETUP",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = BrassLight
                )

                Spacer(modifier = Modifier.height(16.dp))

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
                            SectionLabel("YOUR NAME")
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { v -> nameInput = v.take(16) },
                                label = { Text("Your Name") },
                                leadingIcon = {
                                    LudoGotiGraphic(
                                        color = PlayerColor.RED,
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

                            Spacer(modifier = Modifier.height(16.dp))

                            GameButton(
                                text = if (onlineWorking) "CREATING ROOM..." else "CREATE ROOM",
                                onClick = {
                                    if (!onlineWorking) {
                                        onCreateOnlineRoom(nameInput.ifBlank { "Player 1" })
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                buttonHeight = 58.dp,
                                fontSize = 17.sp
                            )

                            Spacer(modifier = Modifier.height(22.dp))
                            SectionLabel("JOIN A FRIEND")
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = roomCodeInput,
                                onValueChange = { v ->
                                    roomCodeInput = v.uppercase()
                                        .filter { it.isLetterOrDigit() }.take(6)
                                },
                                label = { Text("Room Code") },
                                placeholder = { Text("ABC234") },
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

                            Spacer(modifier = Modifier.height(10.dp))

                            GameButton(
                                text = if (onlineWorking) "JOINING..." else "JOIN ROOM",
                                onClick = {
                                    if (!onlineWorking) {
                                        onJoinOnlineRoom(
                                            roomCodeInput,
                                            nameInput.ifBlank { "Player" }
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                face = LudoBlue,
                                edge = LudoBlueDark,
                                highlight = LudoBlueLight,
                                buttonHeight = 58.dp,
                                fontSize = 17.sp
                            )

                            onlineState.errorMessage?.let { message ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = message,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LudoRedDark
                                )
                            }
                        }
                    }
                }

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
