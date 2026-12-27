package com.example.ludomobileapp.domain

import com.example.ludomobileapp.model.BoardCoordinates
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.model.PlayerColor
import kotlin.random.Random

class LudoEngine(private val random: Random = Random.Default) {

    fun initGame(
        gameMode: GameMode,
        playerColors: List<PlayerColor> = listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE),
        playerNames: List<String> = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
        isBotFlags: List<Boolean> = listOf(false, true, true, true),
        roomCode: String? = null
    ): GameState {
        require(playerColors.size in 2..4) { "Ludo needs 2 to 4 players" }
        require(playerColors.distinct().size == playerColors.size) { "Player colours must be unique" }
        val players = playerColors.indices.map { i ->
            Player(
                color = playerColors[i],
                name = playerNames.getOrElse(i) { "Player ${i + 1}" },
                isBot = isBotFlags.getOrElse(i) { false }
            )
        }
        val firstPlayerName = players.firstOrNull()?.name ?: "Player 1"
        return GameState(
            gameMode = gameMode,
            players = players,
            currentPlayerIndex = 0,
            diceValue = null,
            hasRolled = false,
            consecutiveSixes = 0,
            movableTokenIds = emptyList(),
            winner = null,
            gameStatus = GameStatus.PLAYING,
            statusMessage = "$firstPlayerName's turn! Tap dice to roll.",
            roomCode = roomCode
        )
    }

    fun rollDice(state: GameState, fixedDiceValue: Int? = null): GameState {
        if (state.hasRolled || state.gameStatus != GameStatus.PLAYING) return state
        val currentPlayer = state.currentPlayer ?: return state
        val roll = (fixedDiceValue ?: random.nextInt(1, 7)).also {
            require(it in 1..6) { "Dice value must be 1..6" }
        }

        val newConsecutiveSixes = if (roll == 6) state.consecutiveSixes + 1 else 0

        if (newConsecutiveSixes == 3) {
            val nextIndex = getNextPlayerIndex(state.players, state.currentPlayerIndex)
            val nextPlayerName = state.players[nextIndex].name
            return state.copy(
                diceValue = roll,
                hasRolled = false,
                consecutiveSixes = 0,
                movableTokenIds = emptyList(),
                currentPlayerIndex = nextIndex,
                statusMessage = "${currentPlayer.name} rolled 3 sixes in a row! Turn passed to $nextPlayerName."
            )
        }

        val movable = getMovableTokenIds(currentPlayer, roll)
        val msg = if (movable.isEmpty()) {
            "${currentPlayer.name} rolled a $roll, but has no valid moves!"
        } else {
            "${currentPlayer.name} rolled a $roll! Select a highlighted token to move."
        }

        return state.copy(
            diceValue = roll,
            hasRolled = true,
            consecutiveSixes = newConsecutiveSixes,
            movableTokenIds = movable,
            statusMessage = msg
        )
    }

    fun passTurnNoMoves(state: GameState): GameState {
        if (!state.hasRolled || state.movableTokenIds.isNotEmpty()) return state
        val rolledSix = state.diceValue == 6
        return if (rolledSix && state.consecutiveSixes < 3) {
            val currentPlayerName = state.currentPlayer?.name ?: "Player"
            state.copy(
                hasRolled = false,
                diceValue = null,
                movableTokenIds = emptyList(),
                statusMessage = "$currentPlayerName rolled 6! Roll again."
            )
        } else {
            val nextIndex = getNextPlayerIndex(state.players, state.currentPlayerIndex)
            val nextPlayerName = state.players[nextIndex].name
            state.copy(
                hasRolled = false,
                diceValue = null,
                consecutiveSixes = 0,
                movableTokenIds = emptyList(),
                currentPlayerIndex = nextIndex,
                statusMessage = "No valid moves. $nextPlayerName's turn!"
            )
        }
    }

    fun moveToken(state: GameState, tokenId: Int): GameState {
        if (!state.hasRolled || tokenId !in state.movableTokenIds) return state
        val currentPlayer = state.currentPlayer ?: return state
        val dice = state.diceValue ?: return state

        val tokenToMove = currentPlayer.tokens.find { it.id == tokenId } ?: return state
        val newStepCount = if (tokenToMove.isHome) 0 else tokenToMove.stepCount + dice

        val updatedToken = tokenToMove.copy(stepCount = newStepCount)
        val updatedCurrentPlayerTokens = currentPlayer.tokens.map {
            if (it.id == tokenId) updatedToken else it
        }
        val updatedCurrentPlayer = currentPlayer.copy(tokens = updatedCurrentPlayerTokens)

        var capturedOpponent = false
        var capturedPlayerName = ""

        val newGlobalIndex = updatedToken.getGlobalTrackIndex()
        val isSafeTile = newGlobalIndex != null && newGlobalIndex in BoardCoordinates.SAFE_TRACK_INDEXES

        val updatedPlayers = state.players.mapIndexed { index, player ->
            if (index == state.currentPlayerIndex) {
                updatedCurrentPlayer
            } else {
                var playerCaptured = false
                val updatedOpponentTokens = player.tokens.map { oppToken ->
                    if (newGlobalIndex != null && !isSafeTile && oppToken.isOnMainTrack && oppToken.getGlobalTrackIndex() == newGlobalIndex) {
                        capturedOpponent = true
                        playerCaptured = true
                        oppToken.copy(stepCount = -1)
                    } else {
                        oppToken
                    }
                }
                if (playerCaptured) capturedPlayerName = player.name
                player.copy(tokens = updatedOpponentTokens)
            }
        }

        if (updatedCurrentPlayer.hasWon) {
            return state.copy(
                players = updatedPlayers,
                winner = updatedCurrentPlayer,
                gameStatus = GameStatus.FINISHED,
                hasRolled = false,
                diceValue = null,
                movableTokenIds = emptyList(),
                statusMessage = "🎉 ${updatedCurrentPlayer.name} HAS WON THE GAME! 🎉"
            )
        }

        val reachedHome = updatedToken.isFinished
        val grantExtraTurn = (dice == 6 && state.consecutiveSixes < 3) || capturedOpponent || reachedHome

        val (nextPlayerIndex, nextConsecutiveSixes) = if (grantExtraTurn) {
            Pair(state.currentPlayerIndex, if (dice == 6) state.consecutiveSixes else 0)
        } else {
            Pair(getNextPlayerIndex(updatedPlayers, state.currentPlayerIndex), 0)
        }

        val nextPlayerName = updatedPlayers[nextPlayerIndex].name
        val moveMsg = when {
            capturedOpponent -> "BOOM! ${currentPlayer.name} captured $capturedPlayerName's token! Extra turn!"
            reachedHome -> "GREAT! ${currentPlayer.name} reached home! Extra turn!"
            dice == 6 -> "${currentPlayer.name} rolled 6! Roll again."
            else -> "${currentPlayer.name} moved. $nextPlayerName's turn!"
        }

        return state.copy(
            players = updatedPlayers,
            currentPlayerIndex = nextPlayerIndex,
            diceValue = null,
            hasRolled = false,
            consecutiveSixes = nextConsecutiveSixes,
            movableTokenIds = emptyList(),
            statusMessage = moveMsg
        )
    }

    fun getMovableTokenIds(player: Player, diceValue: Int): List<Int> {
        return player.tokens.filter { token ->
            when {
                token.isHome -> diceValue == 6
                token.isFinished -> false
                else -> token.stepCount + diceValue <= 56
            }
        }.map { it.id }
    }

    fun getBotBestMove(state: GameState): Int? {
        val movableIds = state.movableTokenIds
        if (movableIds.isEmpty()) return null
        val currentPlayer = state.currentPlayer ?: return null
        val dice = state.diceValue ?: return null

        for (id in movableIds) {
            val token = currentPlayer.tokens.find { it.id == id } ?: continue
            val newStep = if (token.isHome) 0 else token.stepCount + dice
            if (newStep == 56) return id

            val dummyToken = token.copy(stepCount = newStep)
            val globalIdx = dummyToken.getGlobalTrackIndex()
            if (globalIdx != null && globalIdx !in BoardCoordinates.SAFE_TRACK_INDEXES) {
                val canCapture = state.players.filter { it.color != currentPlayer.color }.any { opp ->
                    opp.tokens.any { t -> t.isOnMainTrack && t.getGlobalTrackIndex() == globalIdx }
                }
                if (canCapture) return id
            }
        }

        for (id in movableIds) {
            val token = currentPlayer.tokens.find { it.id == id } ?: continue
            if (token.isHome && dice == 6) return id
        }

        for (id in movableIds) {
            val token = currentPlayer.tokens.find { it.id == id } ?: continue
            val newStep = if (token.isHome) 0 else token.stepCount + dice
            val dummyToken = token.copy(stepCount = newStep)
            val globalIdx = dummyToken.getGlobalTrackIndex()
            if (globalIdx != null && globalIdx in BoardCoordinates.SAFE_TRACK_INDEXES) return id
            if (newStep in 51..56) return id // home stretch / finish is safe
        }

        // Move a token that an opponent could capture next roll, if any.
        for (id in movableIds) {
            val token = currentPlayer.tokens.find { it.id == id } ?: continue
            val idx = token.getGlobalTrackIndex() ?: continue
            if (idx in BoardCoordinates.SAFE_TRACK_INDEXES) continue
            val threatened = state.players.filter { it.color != currentPlayer.color }.any { opp ->
                opp.tokens.any { t ->
                    val oi = t.getGlobalTrackIndex()
                    oi != null && ((idx - oi + 52) % 52) in 1..6
                }
            }
            if (threatened) return id
        }

        return movableIds.maxByOrNull { id ->
            val token = currentPlayer.tokens.find { it.id == id }
            token?.stepCount ?: 0
        }
    }

    private fun getNextPlayerIndex(players: List<Player>, currentIndex: Int): Int {
        if (players.isEmpty()) return 0
        var next = (currentIndex + 1) % players.size
        var attempts = 0
        while (players[next].hasWon && attempts < players.size) {
            next = (next + 1) % players.size
            attempts++
        }
        return next
    }
}
