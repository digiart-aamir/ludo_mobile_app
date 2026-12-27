package com.example.ludomobileapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ludomobileapp.online.OnlinePhase
import com.example.ludomobileapp.ui.screens.GameScreen
import com.example.ludomobileapp.ui.screens.HomeScreen
import com.example.ludomobileapp.ui.screens.OnlineLobbyScreen
import com.example.ludomobileapp.ui.screens.SplashScreen
import com.example.ludomobileapp.ui.theme.LudoMobileAppTheme
import com.example.ludomobileapp.viewmodel.LudoViewModel
import kotlinx.coroutines.delay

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
    val onlineState by viewModel.onlineState.collectAsState()

    // Brief splash, then the existing navigation untouched: a restored
    // match still starts straight on the board, everyone else on home.
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(800)
        showSplash = false
    }
    if (showSplash) {
        SplashScreen()
        return
    }

    // Online flow: entering a room opens the lobby; when the host starts,
    // every phone in the room moves to the board together.
    LaunchedEffect(onlineState.phase, onlineState.roomCode) {
        val current = navController.currentDestination?.route
        when (onlineState.phase) {
            OnlinePhase.LOBBY -> if (current != "lobby") {
                navController.navigate("lobby") { launchSingleTop = true }
            }
            OnlinePhase.PLAYING -> if (current != "game") {
                navController.navigate("game") { launchSingleTop = true }
            }
            else -> Unit
        }
    }

    NavHost(
        navController = navController,
        startDestination = remember { if (gameState.players.isNotEmpty()) "game" else "home" }
    ) {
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
                onlineState = onlineState,
                onCreateOnlineRoom = { name -> viewModel.createOnlineRoom(name) },
                onJoinOnlineRoom = { code, name -> viewModel.joinOnlineRoom(code, name) }
            )
        }

        composable("lobby") {
            OnlineLobbyScreen(
                onlineState = onlineState,
                onStartGame = { viewModel.startOnlineGame() },
                onLeave = {
                    viewModel.resetToLobby()
                    navController.navigate("home") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable("game") {
            GameScreen(
                gameState = gameState,
                onRollDice = { viewModel.rollDice() },
                onTokenClick = { tokenId -> viewModel.onTokenSelected(tokenId) },
                onResetGame = {
                    if (onlineState.inRoom) {
                        // Online rematch = a fresh room, so nobody is left
                        // staring at a board only one phone restarted.
                        viewModel.resetToLobby()
                        navController.navigate("home") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    } else {
                        val mode = gameState.gameMode
                        val count = gameState.players.size
                        val botCount = gameState.players.count { it.isBot }
                        val names = gameState.players.map { it.name }
                        viewModel.startNewGame(mode, count, botCount, names)
                    }
                },
                onBackToHome = {
                    viewModel.resetToLobby()
                    navController.navigate("home") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                isOnline = onlineState.inRoom,
                myColor = onlineState.myColor
            )
        }
    }
}
