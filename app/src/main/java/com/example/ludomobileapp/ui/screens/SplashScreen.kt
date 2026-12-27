package com.example.ludomobileapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.ui.components.LudoGotiGraphic
import com.example.ludomobileapp.ui.components.LudoLogo
import com.example.ludomobileapp.ui.components.RoyalFeltBackground
import com.example.ludomobileapp.ui.theme.BrassLight

/** Brief opening tableau: crest and wordmark on the felt, four pawns lined up. */
@Composable
fun SplashScreen() {
    RoyalFeltBackground {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LudoLogo(titleSize = 68.sp)

                Spacer(modifier = Modifier.height(34.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf(
                        PlayerColor.RED,
                        PlayerColor.GREEN,
                        PlayerColor.YELLOW,
                        PlayerColor.BLUE
                    ).forEach { color ->
                        LudoGotiGraphic(color = color, modifier = Modifier.size(50.dp))
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "SETTING THE TABLE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.5.sp,
                    color = BrassLight.copy(alpha = 0.9f)
                )
            }
        }
    }
}
