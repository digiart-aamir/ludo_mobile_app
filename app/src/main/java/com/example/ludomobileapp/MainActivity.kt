package com.example.ludomobileapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ludomobileapp.ui.screens.GameScreen
import com.example.ludomobileapp.ui.screens.HomeScreen
import com.example.ludomobileapp.ui.screens.OnlineLobbyScreen
import com.example.ludomobileapp.ui.theme.LudoMobileAppTheme
import com.example.ludomobileapp.viewmodel.LudoViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LudoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LudoMobileAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LudoAppNavHost(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun LudoAppNavHost(viewModel: LudoViewModel) {
    val navController = rememberNavController()
    val gameState by viewModel.gameState.collectAsState()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onStartGame = { mode, playerCount, botCount, names ->
                    viewModel.startNewGame(
                        gameMode = mode,
                        playerCount = playerCount,
                        botCount = botCount,
                        playerNames = names
                    )
                    navController.navigate("game")
                },
                onOpenOnlineLobby = {
                    navController.navigate("online_lobby")
                }
            )
        }

        composable("online_lobby") {
            OnlineLobbyScreen(
                currentRoomCode = gameState.roomCode,
                onCreateRoom = { viewModel.createOnlineRoom() },
                onJoinRoom = { code -> viewModel.joinOnlineRoom(code) },
                onStartGame = { navController.navigate("game") },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("game") {
            GameScreen(
                gameState = gameState,
                onRollDice = { viewModel.rollDice() },
                onTokenClick = { tokenId -> viewModel.onTokenSelected(tokenId) },
                onResetGame = {
                    val mode = gameState.gameMode
                    val count = gameState.players.size
                    val botCount = gameState.players.count { it.isBot }
                    val names = gameState.players.map { it.name }
                    viewModel.startNewGame(mode, count, botCount, names)
                },
                onBackToHome = {
                    viewModel.resetToLobby()
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
