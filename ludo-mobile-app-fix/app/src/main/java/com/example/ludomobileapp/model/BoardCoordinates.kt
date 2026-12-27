package com.example.ludomobileapp.model

data class GridPos(val row: Float, val col: Float)

object BoardCoordinates {

    val SAFE_TRACK_INDEXES = setOf(0, 8, 13, 21, 26, 34, 39, 47)

    val MAIN_TRACK_POSITIONS: List<GridPos> = listOf(
        GridPos(6f, 1f),  // 0 - RED START
        GridPos(6f, 2f),  // 1
        GridPos(6f, 3f),  // 2
        GridPos(6f, 4f),  // 3
        GridPos(6f, 5f),  // 4
        GridPos(5f, 6f),  // 5
        GridPos(4f, 6f),  // 6
        GridPos(3f, 6f),  // 7
        GridPos(2f, 6f),  // 8 - SAFE STAR
        GridPos(1f, 6f),  // 9
        GridPos(0f, 6f),  // 10
        GridPos(0f, 7f),  // 11
        GridPos(0f, 8f),  // 12
        GridPos(1f, 8f),  // 13 - GREEN START
        GridPos(2f, 8f),  // 14
        GridPos(3f, 8f),  // 15
        GridPos(4f, 8f),  // 16
        GridPos(5f, 8f),  // 17
        GridPos(6f, 9f),  // 18
        GridPos(6f, 10f), // 19
        GridPos(6f, 11f), // 20
        GridPos(6f, 12f), // 21 - SAFE STAR
        GridPos(6f, 13f), // 22
        GridPos(6f, 14f), // 23
        GridPos(7f, 14f), // 24
        GridPos(8f, 14f), // 25
        GridPos(8f, 13f), // 26 - YELLOW START
        GridPos(8f, 12f), // 27
        GridPos(8f, 11f), // 28
        GridPos(8f, 10f), // 29
        GridPos(8f, 9f),  // 30
        GridPos(9f, 8f),  // 31
        GridPos(10f, 8f), // 32
        GridPos(11f, 8f), // 33
        GridPos(12f, 8f), // 34 - SAFE STAR
        GridPos(13f, 8f), // 35
        GridPos(14f, 8f), // 36
        GridPos(14f, 7f), // 37
        GridPos(14f, 6f), // 38
        GridPos(13f, 6f), // 39 - BLUE START
        GridPos(12f, 6f), // 40
        GridPos(11f, 6f), // 41
        GridPos(10f, 6f), // 42
        GridPos(9f, 6f),  // 43
        GridPos(8f, 5f),  // 44
        GridPos(8f, 4f),  // 45
        GridPos(8f, 3f),  // 46
        GridPos(8f, 2f),  // 47 - SAFE STAR
        GridPos(8f, 1f),  // 48
        GridPos(8f, 0f),  // 49
        GridPos(7f, 0f),  // 50
        GridPos(6f, 0f)   // 51
    )

    fun getHomeStretchPos(color: PlayerColor, stepCount: Int): GridPos {
        val index = stepCount - 51 // 0 to 5
        return when (color) {
            PlayerColor.RED -> when (index) {
                0 -> GridPos(7f, 1f)
                1 -> GridPos(7f, 2f)
                2 -> GridPos(7f, 3f)
                3 -> GridPos(7f, 4f)
                4 -> GridPos(7f, 5f)
                else -> GridPos(7f, 6.5f)
            }
            PlayerColor.GREEN -> when (index) {
                0 -> GridPos(1f, 7f)
                1 -> GridPos(2f, 7f)
                2 -> GridPos(3f, 7f)
                3 -> GridPos(4f, 7f)
                4 -> GridPos(5f, 7f)
                else -> GridPos(6.5f, 7f)
            }
            PlayerColor.YELLOW -> when (index) {
                0 -> GridPos(7f, 13f)
                1 -> GridPos(7f, 12f)
                2 -> GridPos(7f, 11f)
                3 -> GridPos(7f, 10f)
                4 -> GridPos(7f, 9f)
                else -> GridPos(7f, 7.5f)
            }
            PlayerColor.BLUE -> when (index) {
                0 -> GridPos(13f, 7f)
                1 -> GridPos(12f, 7f)
                2 -> GridPos(11f, 7f)
                3 -> GridPos(10f, 7f)
                4 -> GridPos(9f, 7f)
                else -> GridPos(7.5f, 7f)
            }
        }
    }

    fun getHomeBaseSlotPos(color: PlayerColor, tokenId: Int): GridPos {
        return when (color) {
            PlayerColor.RED -> when (tokenId) {
                0 -> GridPos(1.3f, 1.3f)
                1 -> GridPos(1.3f, 3.3f)
                2 -> GridPos(3.3f, 1.3f)
                else -> GridPos(3.3f, 3.3f)
            }
            PlayerColor.GREEN -> when (tokenId) {
                0 -> GridPos(1.3f, 10.3f)
                1 -> GridPos(1.3f, 12.3f)
                2 -> GridPos(3.3f, 10.3f)
                else -> GridPos(3.3f, 12.3f)
            }
            PlayerColor.YELLOW -> when (tokenId) {
                0 -> GridPos(10.3f, 10.3f)
                1 -> GridPos(10.3f, 12.3f)
                2 -> GridPos(12.3f, 10.3f)
                else -> GridPos(12.3f, 12.3f)
            }
            PlayerColor.BLUE -> when (tokenId) {
                0 -> GridPos(10.3f, 1.3f)
                1 -> GridPos(10.3f, 3.3f)
                2 -> GridPos(12.3f, 1.3f)
                else -> GridPos(12.3f, 3.3f)
            }
        }
    }

    /** Finished tokens sit side by side in their centre triangle instead of stacking exactly. */
    fun getFinishedPos(color: PlayerColor, tokenId: Int): GridPos {
        val along = (tokenId - 1.5f) * 0.42f
        return when (color) {
            PlayerColor.RED -> GridPos(7f + along, 6.2f)
            PlayerColor.GREEN -> GridPos(6.2f, 7f + along)
            PlayerColor.YELLOW -> GridPos(7f + along, 7.8f)
            PlayerColor.BLUE -> GridPos(7.8f, 7f + along)
        }
    }

    fun getTokenGridPos(token: Token): GridPos {
        return when {
            token.isHome -> getHomeBaseSlotPos(token.color, token.id)
            token.isFinished -> getFinishedPos(token.color, token.id)
            token.isInHomeStretch -> getHomeStretchPos(token.color, token.stepCount)
            token.isOnMainTrack -> {
                val globalIndex = token.getGlobalTrackIndex() ?: 0
                MAIN_TRACK_POSITIONS[globalIndex]
            }
            else -> GridPos(7f, 7f)
        }
    }
}
