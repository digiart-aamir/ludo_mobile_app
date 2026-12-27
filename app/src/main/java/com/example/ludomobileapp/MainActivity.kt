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
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.online.OnlinePhase
import com.example.ludomobileapp.ui.screens.GameScreen
import com.example.ludomobileapp.ui.screens.HomeScreen
import com.example.ludomobileapp.ui.screens.LocalSetupScreen
import com.example.ludomobileapp.ui.screens.OnlineLobbyScreen
import com.example.ludomobileapp.ui.screens.OnlineSetupScreen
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

    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val musicEnabled by viewModel.musicEnabled.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()
    val selectedTheme by viewModel.selectedTheme.collectAsState()
    val activeTaunt by viewModel.activeTaunt.collectAsState()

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
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                vibrationEnabled = vibrationEnabled,
                selectedTheme = selectedTheme,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onToggleVibration = { viewModel.toggleVibration(it) },
                onSelectTheme = { viewModel.selectTheme(it) },
                onSelectVsBot = { navController.navigate("setup_local/VS_BOT") },
                onSelectPassAndPlay = { navController.navigate("setup_local/PASS_AND_PLAY") },
                onSelectOnlineRoom = { navController.navigate("setup_online") }
            )
        }

        composable("setup_local/{mode}") { backStackEntry ->
            val modeArg = backStackEntry.arguments?.getString("mode")
            val gameMode = if (modeArg == "PASS_AND_PLAY") GameMode.PASS_AND_PLAY else GameMode.VS_BOT

            LocalSetupScreen(
                gameMode = gameMode,
                onStartGame = { mode, playerCount, botCount, names ->
                    viewModel.startNewGame(
                        gameMode = mode,
                        playerCount = playerCount,
                        botCount = botCount,
                        playerNames = names
                    )
                    navController.navigate("game") {
                        popUpTo("home")
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("setup_online") {
            OnlineSetupScreen(
                onlineState = onlineState,
                onCreateOnlineRoom = { name -> viewModel.createOnlineRoom(name) },
                onJoinOnlineRoom = { code, name -> viewModel.joinOnlineRoom(code, name) },
                onBack = {
                    viewModel.clearOnlineError()
                    navController.popBackStack()
                }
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
                myColor = onlineState.myColor,
                soundEnabled = soundEnabled,
                musicEnabled = musicEnabled,
                vibrationEnabled = vibrationEnabled,
                selectedTheme = selectedTheme,
                activeTaunt = activeTaunt,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onToggleVibration = { viewModel.toggleVibration(it) },
                onSelectTheme = { viewModel.selectTheme(it) },
                onSendTaunt = { viewModel.sendTaunt(it) }
            )
        }
    }
}
