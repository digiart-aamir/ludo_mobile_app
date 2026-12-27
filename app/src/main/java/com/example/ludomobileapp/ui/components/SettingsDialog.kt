package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ludomobileapp.ui.theme.*

/**
 * Royal table styled Settings Dialog.
 */
@Composable
fun SettingsDialog(
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    vibrationEnabled: Boolean,
    selectedTheme: String = "Royal Felt",
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(0.92f)
                .shadow(16.dp, RoundedCornerShape(24.dp))
        ) {
            WoodPanel(corner = 24.dp) {
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.verticalGradient(listOf(Ivory, Cream)))
                        .border(1.5.dp, Brass, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        // Header Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "SETTINGS",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = Ink
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(BrassLight, Brass)))
                                    .border(1.dp, BrassDark, CircleShape)
                                    .clickable(role = Role.Button, onClick = onDismiss)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Settings",
                                    tint = Ink,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Toggles
                        SettingToggleRow(
                            title = "Sound Effects",
                            subtitle = "Dice rolls, pawn movement & capture audio",
                            checked = soundEnabled,
                            onCheckedChange = onToggleSound
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingToggleRow(
                            title = "Background Music",
                            subtitle = "Ambient royal table music",
                            checked = musicEnabled,
                            onCheckedChange = onToggleMusic
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingToggleRow(
                            title = "Haptic Vibration",
                            subtitle = "Vibrate on dice rolls & turns",
                            checked = vibrationEnabled,
                            onCheckedChange = onToggleVibration
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Theme Selection
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "BOARD THEME",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = BrassDark
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(Modifier.weight(1f).height(1.5.dp).background(Brass.copy(alpha = 0.65f)))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Royal Felt", "Emerald", "Classic").forEach { theme ->
                                ThemeChip(
                                    name = theme,
                                    isSelected = selectedTheme == theme,
                                    onClick = { onSelectTheme(theme) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        GameButton(
                            text = "CLOSE",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            buttonHeight = 52.dp,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Ivory)
            .border(1.dp, BrassDark.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = Ink.copy(alpha = 0.65f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ivory,
                checkedTrackColor = LudoGreen,
                uncheckedThumbColor = Ink.copy(alpha = 0.6f),
                uncheckedTrackColor = Cream
            )
        )
    }
}

@Composable
private fun ThemeChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) BrassLight else Cream)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) BrassDark else BrassDark.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Text(
            text = name,
            fontSize = 12.5.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            color = Ink
        )
    }
}
