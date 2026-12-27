package com.example.ludomobileapp.domain

import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.Player
import com.example.ludomobileapp.model.PlayerColor
import com.example.ludomobileapp.model.Token
import java.util.Base64

/**
 * Small, dependency-free encoding of a [GameState] to one String, so an
 * in-progress match can live in a SavedStateHandle and survive process death.
 * Free-text fields (names, status) are Base64'd so they can contain anything.
 * Returns null on any malformed input instead of throwing.
 */
object GameStateCodec {

    private fun enc(s: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray(Charsets.UTF_8))

    private fun dec(s: String): String =
        String(Base64.getUrlDecoder().decode(s), Charsets.UTF_8)

    fun encode(state: GameState): String {
        val players = state.players.joinToString(";") { p ->
            listOf(
                p.color.name,
                if (p.isBot) "1" else "0",
                enc(p.name),
                p.tokens.joinToString(",") { it.stepCount.toString() }
            ).joinToString(":")
        }
        return listOf(
            "v1",
            state.gameMode.name,
            state.gameStatus.name,
            state.currentPlayerIndex.toString(),
            (state.diceValue ?: 0).toString(),
            if (state.hasRolled) "1" else "0",
            state.consecutiveSixes.toString(),
            state.movableTokenIds.joinToString(","),
            enc(state.statusMessage),
            players,
            state.roomCode ?: ""
        ).joinToString("|")
    }

    fun decode(raw: String?): GameState? {
        if (raw.isNullOrBlank()) return null
        return try {
            val f = raw.split("|")
            if ((f.size != 10 && f.size != 11) || f[0] != "v1") return null
            val players = if (f[9].isEmpty()) emptyList() else f[9].split(";").map { part ->
                val p = part.split(":")
                val color = PlayerColor.valueOf(p[0])
                val steps = p[3].split(",").map { it.toInt() }
                require(steps.size == 4 && steps.all { it == -1 || it in 0..56 })
                Player(
                    color = color,
                    isBot = p[1] == "1",
                    name = dec(p[2]),
                    tokens = steps.mapIndexed { i, step -> Token(id = i, color = color, stepCount = step) }
                )
            }
            val status = GameStatus.valueOf(f[2])
            GameState(
                gameMode = GameMode.valueOf(f[1]),
                players = players,
                currentPlayerIndex = f[3].toInt().coerceIn(0, maxOf(0, players.size - 1)),
                diceValue = f[4].toInt().takeIf { it in 1..6 },
                hasRolled = f[5] == "1",
                isRolling = false,
                consecutiveSixes = f[6].toInt().coerceIn(0, 2),
                movableTokenIds = if (f[7].isEmpty()) emptyList()
                else f[7].split(",").map { it.toInt() }.filter { it in 0..3 },
                winner = if (status == GameStatus.FINISHED) players.firstOrNull { it.hasWon } else null,
                gameStatus = status,
                statusMessage = dec(f[8]),
                roomCode = f.getOrNull(10)?.takeIf { it.isNotBlank() }
            )
        } catch (e: Exception) {
            null
        }
    }
}
