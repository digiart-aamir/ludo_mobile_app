package com.example.ludomobileapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ludomobileapp.domain.GameStateCodec
import com.example.ludomobileapp.domain.LudoEngine
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.online.FirebaseRoomRepository
import com.example.ludomobileapp.online.OnlinePhase
import com.example.ludomobileapp.online.OnlineUiState
import com.example.ludomobileapp.online.RoomSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * One cancellable [gameJob] drives every delayed step (dice animation,
 * no-move pause, bot turns). Starting/resetting a game cancels it first, so a
 * coroutine scheduled for the old match can never roll or move in the new one.
 * The state is mirrored into [SavedStateHandle] so a match survives process death.
 */
class LudoViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val engine = LudoEngine()

    private val _gameState = MutableStateFlow(
        GameStateCodec.decode(savedStateHandle[KEY_STATE]) ?: GameState()
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private var gameJob: Job? = null

    // ---- Settings State ----
    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _musicEnabled = MutableStateFlow(true)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(true)
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    private val _selectedTheme = MutableStateFlow("Royal Felt")
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    // ---- Quick Chat Taunts State ----
    private val _activeTaunt = MutableStateFlow<String?>(null)
    val activeTaunt: StateFlow<String?> = _activeTaunt.asStateFlow()

    fun toggleSound(enabled: Boolean) { _soundEnabled.value = enabled }
    fun toggleMusic(enabled: Boolean) { _musicEnabled.value = enabled }
    fun toggleVibration(enabled: Boolean) { _vibrationEnabled.value = enabled }
    fun selectTheme(theme: String) { _selectedTheme.value = theme }

    fun sendTaunt(message: String) {
        _activeTaunt.value = message
        viewModelScope.launch {
            delay(3500)
            if (_activeTaunt.value == message) {
                _activeTaunt.value = null
            }
        }
    }

    // ---- Online rooms (Firebase Realtime Database) ----
    private val roomRepository = FirebaseRoomRepository()
    private val _onlineState = MutableStateFlow(OnlineUiState())
    val onlineState: StateFlow<OnlineUiState> = _onlineState.asStateFlow()
    private var lastSeenStateVersion: Long = 0L

    val isOnline: Boolean get() = _onlineState.value.inRoom

    private fun isMyOnlineTurn(state: GameState): Boolean {
        val online = _onlineState.value
        if (!online.inRoom) return true
        val me = online.myPlayerId ?: return false
        val mySeatPlayer = online.players.firstOrNull { it.playerId == me } ?: return false
        return state.currentPlayer?.color == mySeatPlayer.color
    }

    fun createOnlineRoom(playerName: String) {
        val name = playerName.trim().take(16).ifBlank { "Player 1" }
        val playerId = roomRepository.newPlayerId()
        _onlineState.value = OnlineUiState(
            phase = OnlinePhase.WORKING, myPlayerId = playerId, isHost = true
        )
        roomRepository.createRoom(
            playerId = playerId,
            playerName = name,
            onSuccess = { code ->
                _onlineState.value = _onlineState.value.copy(
                    phase = OnlinePhase.LOBBY, roomCode = code, mySeat = 0,
                    myColor = com.example.ludomobileapp.online.SEAT_COLORS[0],
                    errorMessage = null
                )
                observeRoom(code)
            },
            onError = { message ->
                _onlineState.value = OnlineUiState(
                    phase = OnlinePhase.ERROR, errorMessage = message
                )
            }
        )
    }

    fun joinOnlineRoom(code: String, playerName: String) {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.length != 6) {
            _onlineState.value = OnlineUiState(
                phase = OnlinePhase.ERROR,
                errorMessage = "Room code is 6 characters. Check it and try again."
            )
            return
        }
        val name = playerName.trim().take(16).ifBlank { "Player" }
        val playerId = roomRepository.newPlayerId()
        _onlineState.value = OnlineUiState(
            phase = OnlinePhase.WORKING, myPlayerId = playerId, isHost = false
        )
        roomRepository.joinRoom(
            code = cleanCode,
            playerId = playerId,
            playerName = name,
            onSuccess = { seat ->
                _onlineState.value = _onlineState.value.copy(
                    phase = OnlinePhase.LOBBY, roomCode = cleanCode, mySeat = seat,
                    myColor = com.example.ludomobileapp.online.SEAT_COLORS[seat],
                    errorMessage = null
                )
                observeRoom(cleanCode)
            },
            onError = { message ->
                _onlineState.value = OnlineUiState(
                    phase = OnlinePhase.ERROR, errorMessage = message
                )
            }
        )
    }

    private fun observeRoom(code: String) {
        roomRepository.observeRoom(
            code = code,
            onSnapshot = { snapshot -> onRoomSnapshot(snapshot) },
            onError = { message ->
                _onlineState.value = _onlineState.value.copy(errorMessage = message)
            }
        )
    }

    private fun onRoomSnapshot(snapshot: RoomSnapshot?) {
        val online = _onlineState.value
        if (snapshot == null) {
            if (online.inRoom) {
                _onlineState.value = OnlineUiState(
                    phase = OnlinePhase.ERROR,
                    errorMessage = "The host closed this room."
                )
            }
            return
        }
        val me = snapshot.players.firstOrNull { it.playerId == online.myPlayerId }
        _onlineState.value = online.copy(
            players = snapshot.players,
            mySeat = me?.seat ?: online.mySeat,
            myColor = me?.color ?: online.myColor,
            isHost = snapshot.hostId == online.myPlayerId,
            phase = when (snapshot.status) {
                "playing", "finished" -> OnlinePhase.PLAYING
                else -> OnlinePhase.LOBBY
            }
        )
        if (snapshot.status == "playing" || snapshot.status == "finished") {
            // Match started: a dropped connection must not free the seat.
            roomRepository.cancelPresence(snapshot.code, me?.seat)
        }
        val encoded = snapshot.encodedState ?: return
        if (snapshot.stateVersion <= lastSeenStateVersion) return
        lastSeenStateVersion = snapshot.stateVersion
        if (snapshot.lastActorId == online.myPlayerId) return // my own echo
        val decoded = GameStateCodec.decode(encoded) ?: return
        gameJob?.cancel()
        setState(decoded.copy(roomCode = snapshot.code, isRolling = false))
        scheduleNextStep()
    }

    /** Host only: deal the board from the lobby seats and publish it. */
    fun startOnlineGame() {
        val online = _onlineState.value
        val code = online.roomCode ?: return
        if (!online.isHost || online.players.size < 2) return
        gameJob?.cancel()
        val players = online.players.sortedBy { it.seat }
        val initial = engine.initGame(
            gameMode = GameMode.ONLINE_ROOM,
            playerColors = players.map { it.color },
            playerNames = players.map { it.name },
            isBotFlags = players.map { false },
            roomCode = code
        )
        lastSeenStateVersion = 1L
        setState(initial)
        _onlineState.value = online.copy(phase = OnlinePhase.PLAYING)
        roomRepository.cancelPresence(code, online.mySeat)
        roomRepository.startGame(
            code = code,
            encodedState = GameStateCodec.encode(initial),
            playerId = online.myPlayerId ?: return,
            onError = { message ->
                _onlineState.value = _onlineState.value.copy(errorMessage = message)
            }
        )
    }

    fun leaveOnlineRoom() {
        val online = _onlineState.value
        val code = online.roomCode
        if (code != null) {
            roomRepository.leaveRoom(
                code = code,
                seat = online.mySeat,
                isHost = online.isHost,
                inLobby = online.phase == OnlinePhase.LOBBY
            )
        } else {
            roomRepository.stopObserving()
        }
        lastSeenStateVersion = 0L
        _onlineState.value = OnlineUiState()
    }

    fun clearOnlineError() {
        if (_onlineState.value.phase == OnlinePhase.ERROR) {
            _onlineState.value = OnlineUiState()
        } else {
            _onlineState.value = _onlineState.value.copy(errorMessage = null)
        }
    }

    /** Publishes the local state after my roll/move so every phone updates. */
    private fun pushOnlineState(state: GameState) {
        val online = _onlineState.value
        val code = online.roomCode ?: return
        val playerId = online.myPlayerId ?: return
        lastSeenStateVersion += 1
        roomRepository.pushGameState(
            code = code,
            encodedState = GameStateCodec.encode(state.copy(isRolling = false)),
            version = lastSeenStateVersion,
            playerId = playerId,
            finished = state.gameStatus == GameStatus.FINISHED,
            onError = { message ->
                _onlineState.value = _onlineState.value.copy(errorMessage = message)
            }
        )
    }

    init {
        val s = _gameState.value
        if (s.gameStatus == GameStatus.PLAYING) scheduleNextStep()
    }

    private fun setState(state: GameState) {
        _gameState.value = state
        savedStateHandle[KEY_STATE] = GameStateCodec.encode(state)
    }

    fun startNewGame(
        gameMode: GameMode,
        playerCount: Int = 4,
        botCount: Int = if (gameMode == GameMode.VS_BOT) 3 else 0,
        playerNames: List<String> = listOf("Player 1", "Bot Alpha", "Bot Beta", "Bot Gamma")
    ) {
        gameJob?.cancel()
        leaveOnlineRoom()
        val count = playerCount.coerceIn(2, 4)
        // 2 players sit opposite each other; 3 and 4 use consecutive corners.
        val colors = when (count) {
            2 -> listOf(PlayerColor.RED, PlayerColor.YELLOW)
            3 -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
            else -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE)
        }
        val bots = botCount.coerceIn(0, count)
        setState(
            engine.initGame(
                gameMode = gameMode,
                playerColors = colors,
                playerNames = (0 until count).map { i ->
                    playerNames.getOrNull(i)?.trim()?.take(16)?.ifBlank { null } ?: "Player ${i + 1}"
                },
                isBotFlags = List(count) { idx -> idx >= count - bots }
            )
        )
        scheduleNextStep()
    }

    /** Human tapped the dice. Ignored on a bot turn or while a step is running. */
    fun rollDice() {
        val state = _gameState.value
        if (state.gameStatus != GameStatus.PLAYING || state.hasRolled || state.isRolling) return
        if (state.currentPlayer?.isBot != false) return
        if (!isMyOnlineTurn(state)) return
        if (gameJob?.isActive == true) return
        gameJob = viewModelScope.launch { performRoll() }
    }

    /** Human tapped a token. Bot tokens are never human-selectable. */
    fun onTokenSelected(tokenId: Int) {
        val state = _gameState.value
        if (state.gameStatus != GameStatus.PLAYING || !state.hasRolled) return
        if (state.currentPlayer?.isBot != false) return
        if (!isMyOnlineTurn(state)) return
        if (tokenId !in state.movableTokenIds) return
        val moved = engine.moveToken(state, tokenId)
        setState(moved)
        if (isOnline) pushOnlineState(moved)
        scheduleNextStep()
    }

    fun resetToLobby() {
        gameJob?.cancel()
        leaveOnlineRoom()
        setState(GameState(gameStatus = GameStatus.LOBBY))
    }

    /** After any state change: finish a no-move roll, or run bot turns until a human is up. */
    private fun scheduleNextStep() {
        if (gameJob?.isActive == true) return
        val s = _gameState.value
        if (s.gameStatus != GameStatus.PLAYING) return
        // Online: only the current player's phone finishes a no-move roll;
        // everyone else just watches the synced state.
        val needsStep = if (isOnline) {
            s.hasRolled && s.movableTokenIds.isEmpty() && isMyOnlineTurn(s)
        } else {
            (s.hasRolled && s.movableTokenIds.isEmpty()) || s.currentPlayer?.isBot == true
        }
        if (!needsStep) return
        gameJob = viewModelScope.launch { runAutomaticSteps() }
    }

    private suspend fun performRoll() {
        setState(_gameState.value.copy(isRolling = true))
        delay(500) // dice animation
        val rolled = engine.rollDice(_gameState.value).copy(isRolling = false)
        setState(rolled)
        if (isOnline) pushOnlineState(rolled)
        runAutomaticSteps()
    }

    private suspend fun runAutomaticSteps() {
        while (true) {
            val state = _gameState.value
            if (state.gameStatus != GameStatus.PLAYING) return
            val current = state.currentPlayer ?: return

            if (state.hasRolled && state.movableTokenIds.isEmpty()) {
                if (isOnline && !isMyOnlineTurn(state)) return
                delay(1100) // let the player read why the turn passes
                val passed = engine.passTurnNoMoves(_gameState.value)
                setState(passed)
                if (isOnline) pushOnlineState(passed)
                continue
            }
            if (isOnline) return // no bots online; humans drive every turn
            if (!current.isBot) return // human to roll or choose a token

            if (!state.hasRolled) {
                delay(750)
                setState(_gameState.value.copy(isRolling = true))
                delay(500)
                setState(engine.rollDice(_gameState.value).copy(isRolling = false))
            } else {
                delay(650)
                val move = engine.getBotBestMove(_gameState.value) ?: return
                setState(engine.moveToken(_gameState.value, move))
            }
        }
    }

    private companion object {
        const val KEY_STATE = "ludo_game_state"
    }
}
