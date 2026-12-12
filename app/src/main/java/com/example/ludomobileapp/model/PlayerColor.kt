package com.example.ludomobileapp.model

enum class PlayerColor(
    val displayName: String,
    val startTrackIndex: Int,
    val entranceTrackIndex: Int,
    val homeBoxStartRow: Int,
    val homeBoxStartCol: Int
) {
    RED("Red", startTrackIndex = 0, entranceTrackIndex = 50, homeBoxStartRow = 0, homeBoxStartCol = 0),
    GREEN("Green", startTrackIndex = 13, entranceTrackIndex = 11, homeBoxStartRow = 0, homeBoxStartCol = 9),
    YELLOW("Yellow", startTrackIndex = 26, entranceTrackIndex = 24, homeBoxStartRow = 9, homeBoxStartCol = 9),
    BLUE("Blue", startTrackIndex = 39, entranceTrackIndex = 37, homeBoxStartRow = 9, homeBoxStartCol = 0)
}
