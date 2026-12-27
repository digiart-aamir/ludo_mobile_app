package com.example.ludomobileapp.model

enum class GameStatus {
    LOBBY, PLAYING, FINISHED
}

data class GameState(
    val gameMode: GameMode = GameMode.VS_BOT,
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val diceValue: Int? = null,
    val hasRolled: Boolean = false,
    val isRolling: Boolean = false,
    val consecutiveSixes: Int = 0,
    val movableTokenIds: List<Int> = emptyList(),
    val winner: Player? = null,
    val gameStatus: GameStatus = GameStatus.LOBBY,
    val statusMessage: String = "Welcome to Ludo Club!",
    val roomCode: String? = null
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)
}
