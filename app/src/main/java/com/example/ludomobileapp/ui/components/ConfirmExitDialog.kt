package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ludomobileapp.ui.theme.*

/**
 * Royal table styled dialog confirming match forfeit / exit or restart.
 */
@Composable
fun ConfirmExitDialog(
    title: String = "EXIT MATCH?",
    message: String = "Are you sure you want to leave the match? Current progress will be lost.",
    confirmText: String = "LEAVE MATCH",
    cancelText: String = "CONTINUE PLAYING",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .padding(24.dp)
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
                        Text(
                            text = title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = message,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Ink.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            GameButton(
                                text = cancelText,
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                                buttonHeight = 52.dp,
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            GameButton(
                                text = confirmText,
                                onClick = onConfirm,
                                modifier = Modifier.weight(1f),
                                face = LudoRed,
                                edge = LudoRedDark,
                                highlight = LudoRedLight,
                                buttonHeight = 52.dp,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
