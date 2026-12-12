package com.example.ludomobileapp.model

enum class GameMode(val title: String, val description: String) {
    VS_BOT("Play vs Computer", "Single player mode against smart AI bots"),
    PASS_AND_PLAY("Pass & Play", "Play locally with friends on the same device"),
    ONLINE_ROOM("Online Room", "Create or join a game room with friends using a room code")
}
