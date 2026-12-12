package com.example.ludomobileapp

import com.example.ludomobileapp.domain.LudoEngine
import com.example.ludomobileapp.model.GameMode
import com.example.ludomobileapp.model.GameStatus
import com.example.ludomobileapp.model.PlayerColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LudoEngineTest {

    private lateinit var engine: LudoEngine

    @Before
    fun setUp() {
        engine = LudoEngine()
    }

    @Test
    fun testInitGame_createsCorrectInitialState() {
        val state = engine.initGame(GameMode.VS_BOT)
        assertEquals(GameStatus.PLAYING, state.gameStatus)
        assertEquals(4, state.players.size)
        assertEquals(0, state.currentPlayerIndex)
        assertEquals(PlayerColor.RED, state.currentPlayer?.color)
        assertTrue(state.players[0].tokens.all { it.isHome })
        assertFalse(state.hasRolled)
    }

    @Test
    fun testRollDice_rollingSixAllowsExitHome() {
        val state = engine.initGame(GameMode.VS_BOT)
        val rolledState = engine.rollDice(state, fixedDiceValue = 6)
        assertTrue(rolledState.hasRolled)
        assertEquals(6, rolledState.diceValue)
        assertEquals(listOf(0, 1, 2, 3), rolledState.movableTokenIds)
    }

    @Test
    fun testRollDice_rollingNonSixWithAllTokensAtHome_hasNoMovableTokens() {
        val state = engine.initGame(GameMode.VS_BOT)
        val rolledState = engine.rollDice(state, fixedDiceValue = 5)
        assertTrue(rolledState.hasRolled)
        assertEquals(5, rolledState.diceValue)
        assertTrue(rolledState.movableTokenIds.isEmpty())
    }

    @Test
    fun testMoveToken_tokenExitsHomeOnSix() {
        var state = engine.initGame(GameMode.VS_BOT)
        state = engine.rollDice(state, fixedDiceValue = 6)
        state = engine.moveToken(state, tokenId = 0)

        val redPlayer = state.players[0]
        val token0 = redPlayer.tokens[0]
        assertEquals(0, token0.stepCount)
        assertFalse(token0.isHome)
        assertEquals(0, token0.getGlobalTrackIndex())
        // Extra turn for rolling 6
        assertEquals(0, state.currentPlayerIndex)
    }

    @Test
    fun testMoveToken_captureOpponentToken() {
        var state = engine.initGame(GameMode.PASS_AND_PLAY)

        // Force Red token 0 to index 13 (Green's start, which is a safe spot? No, index 12 is unsafe)
        // Red start is 0. Red step 12 -> global index 12.
        // Green start is 13. Green step 0 -> global index 13.
        // Let's test unsafe tile: Red step 5 -> global 5. Green start is 13.
        // If Green token is at global 5 (Green start is 13, track index 5 is before 13, so Green step = 44).
        val redTokens = state.players[0].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(stepCount = 4) else t
        }
        val greenTokens = state.players[1].tokens.mapIndexed { idx, t ->
            if (idx == 0) t.copy(stepCount = 44) else t // global track index = (13 + 44) % 52 = 5
        }

        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[0] = state.players[0].copy(tokens = redTokens)
        updatedPlayers[1] = state.players[1].copy(tokens = greenTokens)

        state = state.copy(players = updatedPlayers, currentPlayerIndex = 0)
        state = engine.rollDice(state, fixedDiceValue = 1) // Red token moves from 4 to 5 (global 5)
        state = engine.moveToken(state, tokenId = 0)

        // Green token 0 should be captured and sent to home (-1)
        val capturedGreenToken = state.players[1].tokens[0]
        assertTrue(capturedGreenToken.isHome)
        assertEquals(-1, capturedGreenToken.stepCount)
        // Red should get extra turn
        assertEquals(0, state.currentPlayerIndex)
    }

    @Test
    fun testWinningCondition() {
        var state = engine.initGame(GameMode.VS_BOT)

        // Set Red 3 tokens as finished (56), 1 token at 55
        val redTokens = listOf(
            state.players[0].tokens[0].copy(stepCount = 56),
            state.players[0].tokens[1].copy(stepCount = 56),
            state.players[0].tokens[2].copy(stepCount = 56),
            state.players[0].tokens[3].copy(stepCount = 55)
        )
        val updatedPlayers = state.players.toMutableList()
        updatedPlayers[0] = state.players[0].copy(tokens = redTokens)
        state = state.copy(players = updatedPlayers, currentPlayerIndex = 0)

        state = engine.rollDice(state, fixedDiceValue = 1)
        state = engine.moveToken(state, tokenId = 3)

        assertEquals(GameStatus.FINISHED, state.gameStatus)
        assertNotNull(state.winner)
        assertEquals(PlayerColor.RED, state.winner?.color)
    }
}
