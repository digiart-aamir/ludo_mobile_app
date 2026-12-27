package com.example.ludomobileapp.online

import com.example.ludomobileapp.model.PlayerColor
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import java.util.UUID
import kotlin.random.Random

/**
 * Online rooms on Firebase Realtime Database. No login: a device keeps a
 * random player id for the session and joins with a 6-character room code.
 *
 * Database shape:
 *   rooms/{CODE}/
 *     hostId, status ("lobby"|"playing"|"finished"), createdAt
 *     players/{seat}: { playerId, name, color, joinedAt }
 *     game: { encodedState, stateVersion, lastActorId, updatedAt }
 *
 * The whole [com.example.ludomobileapp.model.GameState] is synced as one
 * GameStateCodec string. Only the player whose turn it is writes, and
 * stateVersion increases on every write, so listeners can drop echoes and
 * stale snapshots. This is friendly-game trust, not anti-cheat: database
 * rules in the README only open the rooms/ node.
 */
class FirebaseRoomRepository(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private var listener: ValueEventListener? = null
    private var listenedRef: DatabaseReference? = null

    private fun roomRef(code: String): DatabaseReference =
        database.getReference("rooms").child(code)

    fun newPlayerId(): String = UUID.randomUUID().toString()

    fun generateRoomCode(): String {
        // No 0/O/1/I so codes are easy to read out loud.
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { alphabet[Random.nextInt(alphabet.length)] }.joinToString("")
    }

    /** Creates a room; retries with a fresh code if the code is taken. */
    fun createRoom(
        playerId: String,
        playerName: String,
        onSuccess: (code: String) -> Unit,
        onError: (String) -> Unit,
        attempt: Int = 0
    ) {
        if (attempt >= 5) {
            onError("Could not create a room. Check your internet and try again.")
            return
        }
        val code = generateRoomCode()
        val ref = roomRef(code)
        ref.get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {
                createRoom(playerId, playerName, onSuccess, onError, attempt + 1)
            } else {
                val room = mapOf<String, Any>(
                    "hostId" to playerId,
                    "status" to "lobby",
                    "createdAt" to ServerValue.TIMESTAMP,
                    "players" to mapOf(
                        "0" to playerMap(playerId, playerName, SEAT_COLORS[0])
                    )
                )
                ref.setValue(room)
                    .addOnSuccessListener {
                        markPresence(code, 0)
                        onSuccess(code)
                    }
                    .addOnFailureListener { e -> onError(friendly(e)) }
            }
        }.addOnFailureListener { e -> onError(friendly(e)) }
    }

    /** Joins an existing lobby; assigns the next free seat. */
    fun joinRoom(
        code: String,
        playerId: String,
        playerName: String,
        onSuccess: (seat: Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val ref = roomRef(code)
        ref.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                onError("Room $code not found. Check the code and try again.")
                return@addOnSuccessListener
            }
            val status = snapshot.child("status").getValue(String::class.java) ?: "lobby"
            if (status != "lobby") {
                onError("That match has already started.")
                return@addOnSuccessListener
            }
            val playersNode = snapshot.child("players")
            val taken = playersNode.children.mapNotNull { it.key?.toIntOrNull() }.toSet()
            // Rejoining with the same device id keeps the old seat.
            val existingSeat = playersNode.children.firstOrNull {
                it.child("playerId").getValue(String::class.java) == playerId
            }?.key?.toIntOrNull()
            val seat = existingSeat ?: (0..3).firstOrNull { it !in taken }
            if (seat == null) {
                onError("Room $code is full (4 players).")
                return@addOnSuccessListener
            }
            ref.child("players").child(seat.toString())
                .setValue(playerMap(playerId, playerName, SEAT_COLORS[seat]))
                .addOnSuccessListener {
                    markPresence(code, seat)
                    onSuccess(seat)
                }
                .addOnFailureListener { e -> onError(friendly(e)) }
        }.addOnFailureListener { e -> onError(friendly(e)) }
    }

    fun observeRoom(
        code: String,
        onSnapshot: (RoomSnapshot?) -> Unit,
        onError: (String) -> Unit
    ) {
        stopObserving()
        val ref = roomRef(code)
        val valueListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onSnapshot(if (snapshot.exists()) parse(code, snapshot) else null)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }
        listener = valueListener
        listenedRef = ref
        ref.addValueEventListener(valueListener)
    }

    fun stopObserving() {
        val ref = listenedRef
        val valueListener = listener
        if (ref != null && valueListener != null) ref.removeEventListener(valueListener)
        listener = null
        listenedRef = null
    }

    /** Host starts the match: first game state + status flip in one write. */
    fun startGame(
        code: String,
        encodedState: String,
        playerId: String,
        onError: (String) -> Unit
    ) {
        val updates = mapOf<String, Any>(
            "status" to "playing",
            "game" to gameMap(encodedState, version = 1L, playerId)
        )
        roomRef(code).updateChildren(updates)
            .addOnFailureListener { e -> onError(friendly(e)) }
    }

    /** Pushes the state after my dice roll / token move / turn pass. */
    fun pushGameState(
        code: String,
        encodedState: String,
        version: Long,
        playerId: String,
        finished: Boolean,
        onError: (String) -> Unit
    ) {
        val updates = mutableMapOf<String, Any>(
            "game" to gameMap(encodedState, version, playerId)
        )
        if (finished) updates["status"] = "finished"
        roomRef(code).updateChildren(updates)
            .addOnFailureListener { e -> onError(friendly(e)) }
    }

    /** Leaves the room. The host leaving a lobby closes the room. */
    fun leaveRoom(code: String, seat: Int?, isHost: Boolean, inLobby: Boolean) {
        stopObserving()
        if (isHost && inLobby) {
            roomRef(code).removeValue()
        } else if (seat != null && inLobby) {
            roomRef(code).child("players").child(seat.toString()).removeValue()
        }
        // Mid-match leaving keeps the seat so the board stays intact for
        // everyone else; the match simply waits on that player.
    }

    private fun markPresence(code: String, seat: Int) {
        // If this device drops while still in the lobby, free the seat.
        // Cancelled implicitly once the match starts via a fresh write in
        // startGame? No: onDisconnect stays armed, so only arm it for the
        // lobby and cancel it when the game starts (see cancelPresence).
        roomRef(code).child("players").child(seat.toString())
            .onDisconnect().removeValue()
    }

    fun cancelPresence(code: String, seat: Int?) {
        if (seat == null) return
        roomRef(code).child("players").child(seat.toString())
            .onDisconnect().cancel()
    }

    private fun playerMap(playerId: String, name: String, color: PlayerColor): Map<String, Any> =
        mapOf(
            "playerId" to playerId,
            "name" to name,
            "color" to color.name,
            "joinedAt" to ServerValue.TIMESTAMP
        )

    private fun gameMap(encodedState: String, version: Long, playerId: String): Map<String, Any> =
        mapOf(
            "encodedState" to encodedState,
            "stateVersion" to version,
            "lastActorId" to playerId,
            "updatedAt" to ServerValue.TIMESTAMP
        )

    private fun parse(code: String, snapshot: DataSnapshot): RoomSnapshot {
        val hostId = snapshot.child("hostId").getValue(String::class.java) ?: ""
        val players = snapshot.child("players").children.mapNotNull { child ->
            val seat = child.key?.toIntOrNull() ?: return@mapNotNull null
            val playerId = child.child("playerId").getValue(String::class.java)
                ?: return@mapNotNull null
            val name = child.child("name").getValue(String::class.java) ?: "Player ${seat + 1}"
            val color = runCatching {
                PlayerColor.valueOf(
                    child.child("color").getValue(String::class.java) ?: SEAT_COLORS[seat].name
                )
            }.getOrDefault(SEAT_COLORS.getOrElse(seat) { PlayerColor.RED })
            RoomPlayer(seat, playerId, name, color, isHost = playerId == hostId)
        }.sortedBy { it.seat }
        val game = snapshot.child("game")
        return RoomSnapshot(
            code = code,
            hostId = hostId,
            status = snapshot.child("status").getValue(String::class.java) ?: "lobby",
            players = players,
            encodedState = game.child("encodedState").getValue(String::class.java),
            stateVersion = game.child("stateVersion").getValue(Long::class.java) ?: 0L,
            lastActorId = game.child("lastActorId").getValue(String::class.java)
        )
    }

    private fun friendly(e: Exception): String =
        e.message?.takeIf { it.isNotBlank() }
            ?: "Could not reach the online room. Check your internet."
}
