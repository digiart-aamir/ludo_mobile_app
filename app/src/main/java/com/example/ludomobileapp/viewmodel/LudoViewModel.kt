package com.example.ludomobileapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ludomobileapp.domain.LudoEngine
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.PlayerColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class LudoViewModel(
    private val engine: LudoEngine = LudoEngine()
) : ViewModel() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    fun startNewGame(
        gameMode: GameMode,
        playerCount: Int = 4,
        botCount: Int = if (gameMode == GameMode.VS_BOT) 3 else 0,
        playerNames: List<String> = listOf("Player 1", "Bot Alpha", "Bot Beta", "Bot Gamma")
    ) {
        val colors = listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE).take(playerCount)
        val isBots = List(playerCount) { idx -> idx >= (playerCount - botCount) }
        val names = playerNames.take(playerCount)

        val newState = engine.initGame(
            gameMode = gameMode,
            playerColors = colors,
            playerNames = names,
            isBotFlags = isBots
        )
        _gameState.value = newState
        checkAndExecuteBotTurn()
    }

    fun rollDice() {
        val state = _gameState.value
        if (state.hasRolled || state.isRolling || state.gameStatus != GameStatus.PLAYING) return
        val currentPlayer = state.currentPlayer ?: return

        viewModelScope.launch {
            _gameState.update { it.copy(isRolling = true) }
            delay(500) // Dice rolling animation time

            val rolledState = engine.rollDice(_gameState.value, fixedDiceValue = null)
            _gameState.value = rolledState.copy(isRolling = false)

            if (rolledState.hasRolled && rolledState.movableTokenIds.isEmpty()) {
                delay(1200)
                val nextState = engine.passTurnNoMoves(_gameState.value)
                _gameState.value = nextState
                checkAndExecuteBotTurn()
            } else if (rolledState.hasRolled && rolledState.movableTokenIds.size == 1 && currentPlayer.isBot) {
                // Auto-move for bot
                delay(800)
                onTokenSelected(rolledState.movableTokenIds.first())
            } else {
                checkAndExecuteBotTurn()
            }
        }
    }

    fun onTokenSelected(tokenId: Int) {
        val state = _gameState.value
        if (!state.hasRolled || tokenId !in state.movableTokenIds || state.gameStatus != GameStatus.PLAYING) return

        val nextState = engine.moveToken(state, tokenId)
        _gameState.value = nextState

        if (nextState.gameStatus == GameStatus.PLAYING) {
            checkAndExecuteBotTurn()
        }
    }

    private fun checkAndExecuteBotTurn() {
        val state = _gameState.value
        val currentPlayer = state.currentPlayer ?: return

        if (state.gameStatus == GameStatus.PLAYING && currentPlayer.isBot) {
            viewModelScope.launch {
                delay(1000)
                if (!_gameState.value.hasRolled) {
                    rollDice()
                } else if (_gameState.value.movableTokenIds.isNotEmpty()) {
                    val bestMoveId = engine.getBotBestMove(_gameState.value)
                    if (bestMoveId != null) {
                        delay(600)
                        onTokenSelected(bestMoveId)
                    }
                }
            }
        }
    }

    fun createOnlineRoom(): String {
        val code = (100000..999999).random().toString()
        startNewGame(
            gameMode = GameMode.ONLINE_ROOM,
            playerCount = 4,
            botCount = 0,
            playerNames = listOf("You (Host)", "Waiting...", "Waiting...", "Waiting...")
        )
        _gameState.update { it.copy(roomCode = code, gameStatus = GameStatus.LOBBY) }
        return code
    }

    fun joinOnlineRoom(code: String): Boolean {
        if (code.length != 6) return false
        startNewGame(
            gameMode = GameMode.ONLINE_ROOM,
            playerCount = 4,
            botCount = 0,
            playerNames = listOf("Host Player", "You (Joined)", "Bot 1", "Bot 2")
        )
        _gameState.update { it.copy(roomCode = code, gameStatus = GameStatus.PLAYING) }
        return true
    }

    fun resetToLobby() {
        _gameState.value = GameState(gameStatus = GameStatus.LOBBY)
    }
}
