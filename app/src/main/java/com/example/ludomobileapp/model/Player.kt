package com.example.ludomobileapp.model

data class Player(
    val color: PlayerColor,
    val name: String,
    val isBot: Boolean = false,
    val tokens: List<Token> = List(4) { Token(id = it, color = color) }
) {
    val finishedCount: Int get() = tokens.count { it.isFinished }
    val hasWon: Boolean get() = finishedCount == 4
}
