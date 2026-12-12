package com.example.ludomobileapp.model

data class Token(
    val id: Int,
    val color: PlayerColor,
    val stepCount: Int = -1
) {
    val isHome: Boolean get() = stepCount == -1
    val isFinished: Boolean get() = stepCount == 56
    val isOnMainTrack: Boolean get() = stepCount in 0..50
    val isInHomeStretch: Boolean get() = stepCount in 51..55

    fun getGlobalTrackIndex(): Int? {
        if (!isOnMainTrack) return null
        return (color.startTrackIndex + stepCount) % 52
    }
}
