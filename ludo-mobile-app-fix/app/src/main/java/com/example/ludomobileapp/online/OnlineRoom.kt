package com.example.ludomobileapp.online

import com.example.ludomobileapp.model.PlayerColor

/** One seat in an online room lobby. Seat order is the turn order. */
data class RoomPlayer(
    val seat: Int,
    val playerId: String,
    val name: String,
    val color: PlayerColor,
    val isHost: Boolean
)

/** Live snapshot of rooms/{code} in Realtime Database. */
data class RoomSnapshot(
    val code: String,
    val hostId: String,
    val status: String, // "lobby" | "playing" | "finished"
    val players: List<RoomPlayer>,
    val encodedState: String?,
    val stateVersion: Long,
    val lastActorId: String?
)

enum class OnlinePhase { IDLE, WORKING, LOBBY, PLAYING, ERROR }

data class OnlineUiState(
    val phase: OnlinePhase = OnlinePhase.IDLE,
    val roomCode: String? = null,
    val myPlayerId: String? = null,
    val mySeat: Int? = null,
    val myColor: PlayerColor? = null,
    val isHost: Boolean = false,
    val players: List<RoomPlayer> = emptyList(),
    val errorMessage: String? = null
) {
    val inRoom: Boolean get() = roomCode != null && phase != OnlinePhase.IDLE
}

/** Seat colours in join order: 2 players sit opposite (red/yellow). */
val SEAT_COLORS = listOf(
    PlayerColor.RED, PlayerColor.YELLOW, PlayerColor.GREEN, PlayerColor.BLUE
)
