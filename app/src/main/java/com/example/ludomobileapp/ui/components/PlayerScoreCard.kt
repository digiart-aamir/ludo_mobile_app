package com.example.ludomobileapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.theme.LudoBlue
import com.example.ludomobileapp.ui.theme.LudoGreen
import com.example.ludomobileapp.ui.theme.LudoRed
import com.example.ludomobileapp.ui.theme.LudoYellow

@Composable
fun PlayerScoreCard(
    player: Player,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val playerColor = when (player.color) {
        PlayerColor.RED -> LudoRed
        PlayerColor.GREEN -> LudoGreen
        PlayerColor.YELLOW -> LudoYellow
        PlayerColor.BLUE -> LudoBlue
    }

    val borderColor by animateColorAsState(
        targetValue = if (isActive) playerColor else Color.Transparent,
        animationSpec = tween(400),
        label = "borderColor"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isActive) Color(0xFF1E293B) else Color(0xFF0F172A))
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(vertical = 6.dp, horizontal = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LudoGotiGraphic(
                color = player.color,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = player.name,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (player.isBot) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "🤖",
                            fontSize = 11.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${player.finishedCount}/4 Home",
                        color = Color.LightGray,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Mini home progress dots
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 1..4) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i <= player.finishedCount) playerColor else Color.DarkGray
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
