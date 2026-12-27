package com.example.ludomobileapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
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
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.*

/**
 * Royal table styled Rules & How to Play Dialog.
 */
@Composable
fun RulesDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f)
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
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                    ) {
                        // Header Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "HOW TO PLAY",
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
                                    contentDescription = "Close Rules",
                                    tint = Ink,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Scrollable Rules List
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            RuleCard(
                                number = "1",
                                title = "Unlocking Pawns",
                                description = "Roll a 6 on the dice to bring a pawn out from your base socket onto the start tile.",
                                color = PlayerColor.RED
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            RuleCard(
                                number = "2",
                                title = "Extra Roll Bonus",
                                description = "Rolling a 6 or capturing an opponent's pawn grants you an extra dice roll bonus!",
                                color = PlayerColor.GREEN
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            RuleCard(
                                number = "3",
                                title = "Safe Zones ⭐",
                                description = "Colored start tiles and Star tiles (⭐) are safe zones. Pawns on safe tiles cannot be captured.",
                                color = PlayerColor.YELLOW
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            RuleCard(
                                number = "4",
                                title = "Capturing Opponents",
                                description = "Landing on a cell occupied by an opponent's pawn sends their pawn back to its base!",
                                color = PlayerColor.BLUE
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            RuleCard(
                                number = "5",
                                title = "Winning the Game 👑",
                                description = "Move all 4 of your pawns around the track and into the centre home triangle to win!",
                                color = PlayerColor.RED
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        GameButton(
                            text = "GOT IT!",
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            buttonHeight = 52.dp,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleCard(
    number: String,
    title: String,
    description: String,
    color: PlayerColor
) {
    val palette = paletteFor(color)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Ivory)
            .border(1.dp, BrassDark.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(palette.light, palette.main)))
                .border(1.dp, BrassDark, CircleShape)
        ) {
            Text(
                text = number,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Ivory
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = Ink
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Ink.copy(alpha = 0.75f),
                lineHeight = 16.sp
            )
        }
    }
}
