package com.example.ludomobileapp

import com.example.ludomobileapp.domain.GameStateCodec
import com.example.ludomobileapp.domain.LudoEngine
import com.example.ludomobileapp.model.BoardCoordinates
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameState
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.PlayerColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LudoRulesTest {

    private val engine = LudoEngine(Random(42))

    private fun withSteps(state: GameState, player: Int, vararg steps: Int): GameState {
        val players = state.players.toMutableList()
        players[player] = players[player].copy(
            tokens = players[player].tokens.mapIndexed { i, t -> t.copy(stepCount = steps[i]) }
        )
        return state.copy(players = players)
    }

    @Test fun safeTileCannotBeCaptured() {
        // Red 7 -> 8 (star). Green token already on global 8: (13 + 47) % 52 = 8
        var s = engine.initGame(GameMode.PASS_AND_PLAY)
        s = withSteps(s, 0, 7, -1, -1, -1); s = withSteps(s, 1, 47, -1, -1, -1)
        s = engine.moveToken(engine.rollDice(s, 1), 0)
        assertEquals(47, s.players[1].tokens[0].stepCount)
        assertEquals(1, s.currentPlayerIndex) // no capture, no extra turn
    }

    @Test fun exactRollNeededToFinish() {
        var s = engine.initGame(GameMode.PASS_AND_PLAY)
        s = withSteps(s, 0, 54, 56, 56, 56)
        assertTrue(engine.rollDice(s, 3).movableTokenIds.isEmpty())
        assertEquals(listOf(0), engine.rollDice(s, 2).movableTokenIds)
    }

    @Test fun threeSixesForfeitTurn() {
        var s = engine.initGame(GameMode.PASS_AND_PLAY)
        s = engine.moveToken(engine.rollDice(s, 6), 0)   // out of base
        s = engine.moveToken(engine.rollDice(s, 6), 0)   // 0 -> 6
        s = engine.rollDice(s, 6)                          // third six
        assertEquals(1, s.currentPlayerIndex)
        assertFalse(s.hasRolled)
        assertEquals(6, s.players[0].tokens[0].stepCount)
    }

    @Test fun homeStretchIsPrivateAndOrdered() {
        var s = engine.initGame(GameMode.PASS_AND_PLAY)
        s = withSteps(s, 0, 50, -1, -1, -1)
        s = engine.moveToken(engine.rollDice(s, 1), 0)
        val t = s.players[0].tokens[0]
        assertEquals(51, t.stepCount); assertTrue(t.isInHomeStretch); assertNull(t.getGlobalTrackIndex())
        assertEquals(7f, BoardCoordinates.getTokenGridPos(t).row)
        assertEquals(1f, BoardCoordinates.getTokenGridPos(t).col)
    }

    @Test fun reachingHomeGrantsExtraTurn() {
        var s = engine.initGame(GameMode.PASS_AND_PLAY)
        s = withSteps(s, 0, 55, 10, -1, -1)
        s = engine.moveToken(engine.rollDice(s, 1), 0)
        assertTrue(s.players[0].tokens[0].isFinished)
        assertEquals(0, s.currentPlayerIndex)
    }

    @Test fun noMovePassesTurn() {
        val s = engine.passTurnNoMoves(engine.rollDice(engine.initGame(GameMode.PASS_AND_PLAY), 4))
        assertEquals(1, s.currentPlayerIndex); assertFalse(s.hasRolled)
    }

    @Test fun boardGeometryIsComplete() {
        assertEquals(52, BoardCoordinates.MAIN_TRACK_POSITIONS.size)
        assertEquals(52, BoardCoordinates.MAIN_TRACK_POSITIONS.distinct().size)
        assertEquals(8, BoardCoordinates.SAFE_TRACK_INDEXES.size)
        PlayerColor.entries.forEach { c ->
            assertTrue(c.startTrackIndex in BoardCoordinates.SAFE_TRACK_INDEXES)
        }
    }

    @Test fun codecRoundTripsNamesAndTokens() {
        var s = engine.initGame(
            GameMode.PASS_AND_PLAY,
            playerColors = listOf(PlayerColor.RED, PlayerColor.YELLOW),
            playerNames = listOf("A|b:c;d", "عبدالله 🎲"),
            isBotFlags = listOf(false, true)
        )
        s = withSteps(s, 0, 12, 51, 56, -1)
        val back = GameStateCodec.decode(GameStateCodec.encode(s))
        assertNotNull(back)
        assertEquals(s.players, back!!.players)
        assertEquals(s.statusMessage, back.statusMessage)
        assertNull(GameStateCodec.decode("garbage"))
        assertNull(GameStateCodec.decode(null))
    }

    @Test fun fullBotGamesAlwaysFinish() {
        // The real proof the rules cannot soft-lock: play whole matches.
        for (seed in 1..25) {
            val e = LudoEngine(Random(seed))
            var s = e.initGame(GameMode.VS_BOT, isBotFlags = listOf(true, true, true, true))
            var turns = 0
            while (s.gameStatus == GameStatus.PLAYING && turns < 20000) {
                s = e.rollDice(s); turns++
                if (!s.hasRolled) continue                    // three sixes
                val move = e.getBotBestMove(s)
                s = if (move == null) e.passTurnNoMoves(s) else e.moveToken(s, move)
            }
            assertEquals("seed $seed did not finish in $turns rolls", GameStatus.FINISHED, s.gameStatus)
            assertTrue(s.winner!!.hasWon)
        }
    }

    @Test fun twoAndThreePlayerBotGamesFinish() {
        for ((colors, seed) in listOf(
            listOf(PlayerColor.RED, PlayerColor.YELLOW) to 7,
            listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW) to 9
        )) {
            val e = LudoEngine(Random(seed))
            var s = e.initGame(GameMode.VS_BOT, playerColors = colors,
                isBotFlags = List(colors.size) { true })
            var turns = 0
            while (s.gameStatus == GameStatus.PLAYING && turns < 20000) {
                s = e.rollDice(s); turns++
                if (!s.hasRolled) continue
                val move = e.getBotBestMove(s)
                s = if (move == null) e.passTurnNoMoves(s) else e.moveToken(s, move)
            }
            assertEquals(GameStatus.FINISHED, s.gameStatus)
        }
    }
}
