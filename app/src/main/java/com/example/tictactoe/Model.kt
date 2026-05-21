package com.example.tictactoe

enum class PlayerType {
    X, O;

    val opponent: PlayerType
        get() = if (this == X) O else X
}

enum class GameMode {
    VS_AI, PASS_PLAY
}

enum class Difficulty {
    EASY, MEDIUM, UNBEATABLE
}

enum class WhoGoesFirst {
    PLAYER, AI, RANDOM, ALTERNATE
}

enum class GameTheme {
    ELEGANT_DARK, CLASSIC_SLATE, CYBER_NEON, RETRO_ARCADE, EMERALD_OASIS
}

data class MatchStats(
    val xWins: Int = 0,
    val oWins: Int = 0,
    val ties: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastWinner: PlayerType? = null
)
