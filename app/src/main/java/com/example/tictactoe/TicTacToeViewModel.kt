package com.example.tictactoe

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TicTacToeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("tictactoe_prefs", Context.MODE_PRIVATE)
    private var aiJob: kotlinx.coroutines.Job? = null

    // Core Game States
    private val _board = MutableStateFlow<List<PlayerType?>>(List(9) { null })
    val board: StateFlow<List<PlayerType?>> = _board.asStateFlow()

    private val _activePlayer = MutableStateFlow(PlayerType.X)
    val activePlayer: StateFlow<PlayerType> = _activePlayer.asStateFlow()

    private val _winningLine = MutableStateFlow<List<Int>?>(null)
    val winningLine: StateFlow<List<Int>?> = _winningLine.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()

    private val _isDraw = MutableStateFlow(false)
    val isDraw: StateFlow<Boolean> = _isDraw.asStateFlow()

    // Configuration / Preferences
    private val _gameMode = MutableStateFlow(GameMode.VS_AI)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    private val _aiDifficulty = MutableStateFlow(Difficulty.UNBEATABLE)
    val aiDifficulty: StateFlow<Difficulty> = _aiDifficulty.asStateFlow()

    private val _playerSymbol = MutableStateFlow(PlayerType.X)
    val playerSymbol: StateFlow<PlayerType> = _playerSymbol.asStateFlow()

    private val _whoGoesFirst = MutableStateFlow(WhoGoesFirst.PLAYER)
    val whoGoesFirst: StateFlow<WhoGoesFirst> = _whoGoesFirst.asStateFlow()

    private val _currentGameTheme = MutableStateFlow(GameTheme.ELEGANT_DARK)
    val currentGameTheme: StateFlow<GameTheme> = _currentGameTheme.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    // Persistent Scores and Streaks Grouped in Stats
    private val _stats = MutableStateFlow(MatchStats())
    val stats: StateFlow<MatchStats> = _stats.asStateFlow()

    init {
        loadSettingsAndStats()
        resetGame()
    }

    private fun loadSettingsAndStats() {
        val mode = GameMode.entries.getOrNull(prefs.getInt("game_mode", GameMode.VS_AI.ordinal)) ?: GameMode.VS_AI
        val diff = Difficulty.entries.getOrNull(prefs.getInt("ai_difficulty", Difficulty.UNBEATABLE.ordinal)) ?: Difficulty.UNBEATABLE
        val sym = PlayerType.entries.getOrNull(prefs.getInt("player_symbol", PlayerType.X.ordinal)) ?: PlayerType.X
        val first = WhoGoesFirst.entries.getOrNull(prefs.getInt("who_goes_first", WhoGoesFirst.PLAYER.ordinal)) ?: WhoGoesFirst.PLAYER
        val theme = GameTheme.entries.getOrNull(prefs.getInt("game_theme", GameTheme.ELEGANT_DARK.ordinal)) ?: GameTheme.ELEGANT_DARK
        val sfx = prefs.getBoolean("sound_enabled", true)

        _gameMode.value = mode
        _aiDifficulty.value = diff
        _playerSymbol.value = sym
        _whoGoesFirst.value = first
        _currentGameTheme.value = theme
        _soundEnabled.value = sfx

        val xW = prefs.getInt("x_wins", 0)
        val oW = prefs.getInt("o_wins", 0)
        val tiesCount = prefs.getInt("ties", 0)
        val currStr = prefs.getInt("current_streak", 0)
        val longStr = prefs.getInt("longest_streak", 0)

        _stats.value = MatchStats(
            xWins = xW,
            oWins = oW,
            ties = tiesCount,
            currentStreak = currStr,
            longestStreak = longStr
        )
    }

    fun selectCell(index: Int) {
        if (_isGameOver.value || _isAiThinking.value || _board.value[index] != null) return

        playSfx(SfxType.TAP)
        makeMove(index, _activePlayer.value)
    }

    private fun makeMove(index: Int, player: PlayerType) {
        _board.update { current ->
            current.toMutableList().also { it[index] = player }
        }

        val winCombo = checkWinCombo(_board.value)
        if (winCombo != null) {
            _winningLine.value = winCombo
            _isGameOver.value = true
            handleWin(player)
            return
        }

        if (_board.value.none { it == null }) {
            _isGameOver.value = true
            _isDraw.value = true
            handleTie()
            return
        }

        // Switch Turn
        val nextPlayer = player.opponent
        _activePlayer.value = nextPlayer

        // If VS AI, check if it's the AI's turn
        if (_gameMode.value == GameMode.VS_AI && nextPlayer == aiSymbol()) {
            triggerAiMove()
        }
    }

    private fun handleWin(winner: PlayerType) {
        playSfx(SfxType.WIN)

        _stats.update { current ->
            val isPlayerWin = _gameMode.value == GameMode.PASS_PLAY || winner == _playerSymbol.value
            val nextXWins = if (winner == PlayerType.X) current.xWins + 1 else current.xWins
            val nextOWins = if (winner == PlayerType.O) current.oWins + 1 else current.oWins
            val nextStreak = if (isPlayerWin) current.currentStreak + 1 else 0
            val nextLong = maxOf(current.longestStreak, nextStreak)

            // Save
            prefs.edit().apply {
                putInt("x_wins", nextXWins)
                putInt("o_wins", nextOWins)
                putInt("current_streak", nextStreak)
                putInt("longest_streak", nextLong)
                apply()
            }

            MatchStats(
                xWins = nextXWins,
                oWins = nextOWins,
                ties = current.ties,
                currentStreak = nextStreak,
                longestStreak = nextLong,
                lastWinner = winner
            )
        }
    }

    private fun handleTie() {
        playSfx(SfxType.TIE)

        _stats.update { current ->
            val nextTies = current.ties + 1
            // Save
            prefs.edit().putInt("ties", nextTies).apply()

            current.copy(
                ties = nextTies,
                lastWinner = null
            )
        }
    }

    fun resetGame() {
        aiJob?.cancel()
        _isAiThinking.value = false

        _board.value = List(9) { null }
        _winningLine.value = null
        _isGameOver.value = false
        _isDraw.value = false

        // Determine First Player
        val starter = when (_whoGoesFirst.value) {
            WhoGoesFirst.PLAYER -> if (_gameMode.value == GameMode.VS_AI) _playerSymbol.value else PlayerType.X
            WhoGoesFirst.AI -> if (_gameMode.value == GameMode.VS_AI) aiSymbol() else PlayerType.O
            WhoGoesFirst.RANDOM -> if (Random.nextBoolean()) PlayerType.X else PlayerType.O
            WhoGoesFirst.ALTERNATE -> {
                val winner = _stats.value.lastWinner
                winner?.opponent ?: PlayerType.X
            }
        }
        _activePlayer.value = starter

        if (_gameMode.value == GameMode.VS_AI && starter == aiSymbol()) {
            triggerAiMove()
        }
    }

    fun resetStats() {
        _stats.value = MatchStats()
        prefs.edit().apply {
            putInt("x_wins", 0)
            putInt("o_wins", 0)
            putInt("ties", 0)
            putInt("current_streak", 0)
            putInt("longest_streak", 0)
            apply()
        }
        playSfx(SfxType.BUTTON)
        resetGame()
    }

    // Setters
    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
        prefs.edit().putInt("game_mode", mode.ordinal).apply()
        playSfx(SfxType.BUTTON)
        resetGame()
    }

    fun setAiDifficulty(diff: Difficulty) {
        _aiDifficulty.value = diff
        prefs.edit().putInt("ai_difficulty", diff.ordinal).apply()
        playSfx(SfxType.BUTTON)
        resetGame()
    }

    fun setPlayerSymbol(sym: PlayerType) {
        _playerSymbol.value = sym
        prefs.edit().putInt("player_symbol", sym.ordinal).apply()
        playSfx(SfxType.BUTTON)
        resetGame()
    }

    fun setWhoGoesFirst(first: WhoGoesFirst) {
        _whoGoesFirst.value = first
        prefs.edit().putInt("who_goes_first", first.ordinal).apply()
        playSfx(SfxType.BUTTON)
        resetGame()
    }

    fun setGameTheme(theme: GameTheme) {
        _currentGameTheme.value = theme
        prefs.edit().putInt("game_theme", theme.ordinal).apply()
        playSfx(SfxType.BUTTON)
    }

    fun toggleSound() {
        val newVal = !_soundEnabled.value
        _soundEnabled.value = newVal
        prefs.edit().putBoolean("sound_enabled", newVal).apply()
        playSfx(SfxType.BUTTON)
    }

    // AI Implementation
    private fun triggerAiMove() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _isAiThinking.value = true
            try {
                // Simulate realistic human decision-making pause
                delay(500 + Random.nextLong(200, 500))

                val bestMove = calculateAiMove()
                if (bestMove in 0..8) {
                    makeMove(bestMove, aiSymbol())
                }
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    private fun aiSymbol(): PlayerType = _playerSymbol.value.opponent

    private fun calculateAiMove(): Int {
        val board = _board.value
        val ai = aiSymbol()
        val human = _playerSymbol.value

        // 1. EASY: Pick a random empty space
        if (_aiDifficulty.value == Difficulty.EASY) {
            return getRandomMove()
        }

        // 2. MEDIUM: 60% unbeatable moves, 40% easier paths OR win/block prioritizing
        if (_aiDifficulty.value == Difficulty.MEDIUM) {
            if (Random.nextDouble() > 0.6) {
                return getRandomMove()
            }
        }

        // 3. UNBEATABLE & prioritized MEDIUM: Try to win, block, or run minimax
        // Win block checks
        val winMove = findImmediateWinningMove(board, ai)
        if (winMove != -1) return winMove

        val blockMove = findImmediateWinningMove(board, human)
        if (blockMove != -1) return blockMove

        // Strategic center or corners for speed/tactical feel
        if (board[4] == null) return 4

        // Minimax AI
        return getBestMinimaxMove()
    }

    private fun findImmediateWinningMove(tempBoard: List<PlayerType?>, player: PlayerType): Int {
        for (i in 0..8) {
            if (tempBoard[i] == null) {
                val copy = tempBoard.toMutableList()
                copy[i] = player
                if (checkWinCombo(copy) != null) {
                    return i
                }
            }
        }
        return -1
    }

    private fun getRandomMove(): Int {
        val empties = _board.value.indices.filter { _board.value[it] == null }
        return if (empties.isNotEmpty()) empties.random() else -1
    }

    private fun getBestMinimaxMove(): Int {
        val currentBoard = _board.value.toMutableList()
        val ai = aiSymbol()
        val human = _playerSymbol.value

        var bestScore = -1000
        var bestMove = -1

        for (i in 0..8) {
            if (currentBoard[i] == null) {
                currentBoard[i] = ai
                val score = minimax(currentBoard, 0, false, ai, human)
                currentBoard[i] = null
                if (score > bestScore) {
                    bestScore = score
                    bestMove = i
                }
            }
        }
        return if (bestMove != -1) bestMove else getRandomMove()
    }

    private fun minimax(
        simulatedBoard: MutableList<PlayerType?>,
        depth: Int,
        isMaximizing: Boolean,
        ai: PlayerType,
        human: PlayerType
    ): Int {
        val winCombo = checkWinCombo(simulatedBoard)
        if (winCombo != null) {
            val winner = simulatedBoard[winCombo[0]]
            return if (winner == ai) 10 - depth else depth - 10
        }
        if (simulatedBoard.none { it == null }) return 0

        if (isMaximizing) {
            var bestVal = -1000
            for (i in 0..8) {
                if (simulatedBoard[i] == null) {
                    simulatedBoard[i] = ai
                    val value = minimax(simulatedBoard, depth + 1, false, ai, human)
                    simulatedBoard[i] = null
                    bestVal = maxOf(bestVal, value)
                }
            }
            return bestVal
        } else {
            var bestVal = 1000
            for (i in 0..8) {
                if (simulatedBoard[i] == null) {
                    simulatedBoard[i] = human
                    val value = minimax(simulatedBoard, depth + 1, true, ai, human)
                    simulatedBoard[i] = null
                    bestVal = minOf(bestVal, value)
                }
            }
            return bestVal
        }
    }

    private fun checkWinCombo(checkBoard: List<PlayerType?>): List<Int>? {
        val winningLines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (line in winningLines) {
            val cell0 = checkBoard[line[0]]
            if (cell0 != null && cell0 == checkBoard[line[1]] && cell0 == checkBoard[line[2]]) {
                return line
            }
        }
        return null
    }

    private fun playSfx(type: SfxType) {
        if (_soundEnabled.value) {
            when (type) {
                SfxType.TAP -> SoundSynth.playTap()
                SfxType.WIN -> SoundSynth.playWin()
                SfxType.TIE -> SoundSynth.playTie()
                SfxType.BUTTON -> SoundSynth.playButton()
            }
        }
    }

    private enum class SfxType {
        TAP, WIN, TIE, BUTTON
    }
}
