package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictactoe.CustomThemePalette
import com.example.tictactoe.Difficulty
import com.example.tictactoe.GameMode
import com.example.tictactoe.GameTheme
import com.example.tictactoe.PlayerType
import com.example.tictactoe.TicTacToeThemes
import com.example.tictactoe.TicTacToeViewModel
import com.example.tictactoe.WhoGoesFirst
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    private val viewModel: TicTacToeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TicTacToeScreen(viewModel = viewModel)
            }
        }
    }
}

// Sparkly Confetti Particle details
data class SparkleConfetti(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    var alpha: Float = 1f
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(viewModel: TicTacToeViewModel) {
    val haptic = LocalHapticFeedback.current

    // Gather states
    val board by viewModel.board.collectAsState()
    val activePlayer by viewModel.activePlayer.collectAsState()
    val winningLine by viewModel.winningLine.collectAsState()
    val isGameOver by viewModel.isGameOver.collectAsState()
    val isDraw by viewModel.isDraw.collectAsState()
    val gameMode by viewModel.gameMode.collectAsState()
    val aiDifficulty by viewModel.aiDifficulty.collectAsState()
    val playerSymbol by viewModel.playerSymbol.collectAsState()
    val whoGoesFirst by viewModel.whoGoesFirst.collectAsState()
    val currentGameTheme by viewModel.currentGameTheme.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val stats by viewModel.stats.collectAsState()

    // Grab theme palettes
    val palette = remember(currentGameTheme) { TicTacToeThemes.getPalette(currentGameTheme) }

    // Particle explosion logic upon a fresh win
    val confettiList = remember { mutableStateListOf<SparkleConfetti>() }
    var boardWidth by remember { mutableStateOf(0f) }
    var boardHeight by remember { mutableStateOf(0f) }

    LaunchedEffect(isGameOver) {
        if (isGameOver && !isDraw && boardWidth > 0f) {
            // Spawn 65 colorful particles from the center
            val colors = listOf(palette.xColor, palette.oColor, palette.highlightColor, Color.Yellow, Color.White)
            confettiList.clear()
            repeat(65) {
                confettiList.add(
                    SparkleConfetti(
                        x = boardWidth / 2f,
                        y = boardHeight / 2f,
                        vx = (Random.nextFloat() * 16f - 8f),
                        vy = (Random.nextFloat() * -18f - 4f), // upwards blast
                        color = colors.random(),
                        size = Random.nextFloat() * 14f + 6f
                    )
                )
            }

            // Simple physics loop for particle falling
            val duration = 120 // steps
            for (step in 0 until duration) {
                delay(16)
                for (i in confettiList.indices) {
                    if (i < confettiList.size) {
                        val current = confettiList[i]
                        confettiList[i] = current.copy(
                            x = current.x + current.vx,
                            y = current.y + current.vy + 0.6f, // gravity pull
                            alpha = (current.alpha - 0.012f).coerceAtLeast(0f)
                        )
                    }
                }
            }
            confettiList.clear()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth > 640.dp

            if (isWideScreen) {
                // Side-by-Side Dual Column View for foldables / tablets
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Left Column: Game board & Turn banner
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GameHeaderCompact(
                            gameTheme = currentGameTheme,
                            soundOn = soundEnabled,
                            onThemeToggle = {
                                val nextTheme = GameTheme.entries[(currentGameTheme.ordinal + 1) % GameTheme.entries.size]
                                viewModel.setGameTheme(nextTheme)
                            },
                            onSoundToggle = { viewModel.toggleSound() }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        TurnIndicatorBanner(
                            activePlayer = activePlayer,
                            isAiThinking = isAiThinking,
                            isGameOver = isGameOver,
                            isDraw = isDraw,
                            winningLine = winningLine,
                            playerSymbol = playerSymbol,
                            gameMode = gameMode,
                            palette = palette
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .widthIn(max = 420.dp)
                                .onGloballyPositioned { coordinates ->
                                    boardWidth = coordinates.size.width.toFloat()
                                    boardHeight = coordinates.size.height.toFloat()
                                }
                        ) {
                            TicTacToeGrid(
                                board = board,
                                winningLine = winningLine,
                                isGameOver = isGameOver,
                                palette = palette,
                                onCellClick = { index ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.selectCell(index)
                                }
                            )

                            // Confetti Canvas Overlay
                            if (confettiList.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    confettiList.forEach { sparkle ->
                                        drawCircle(
                                            color = sparkle.color,
                                            radius = sparkle.size,
                                            center = Offset(sparkle.x, sparkle.y),
                                            alpha = sparkle.alpha
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right Column: Controls, game modes & stats
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ResetButtonsRow(
                            onResetGame = { viewModel.resetGame() },
                            onResetStats = { viewModel.resetStats() },
                            palette = palette
                        )

                        ModeSelectorCard(
                            gameMode = gameMode,
                            onModeSelect = { viewModel.setGameMode(it) },
                            palette = palette
                        )

                        if (gameMode == GameMode.VS_AI) {
                            AiControlsCard(
                                aiDifficulty = aiDifficulty,
                                playerSymbol = playerSymbol,
                                whoGoesFirst = whoGoesFirst,
                                onDiffSelect = { viewModel.setAiDifficulty(it) },
                                onSymbolSelect = { viewModel.setPlayerSymbol(it) },
                                onFirstSelect = { viewModel.setWhoGoesFirst(it) },
                                palette = palette
                            )
                        }

                        StatsCard(stats = stats, gameMode = gameMode, palette = palette)
                    }
                }
            } else {
                // Direct Mobile Single Column Layout with clear spacing boundaries
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GameHeaderCompact(
                        gameTheme = currentGameTheme,
                        soundOn = soundEnabled,
                        onThemeToggle = {
                            val nextTheme = GameTheme.entries[(currentGameTheme.ordinal + 1) % GameTheme.entries.size]
                            viewModel.setGameTheme(nextTheme)
                        },
                        onSoundToggle = { viewModel.toggleSound() }
                    )

                    TurnIndicatorBanner(
                        activePlayer = activePlayer,
                        isAiThinking = isAiThinking,
                        isGameOver = isGameOver,
                        isDraw = isDraw,
                        winningLine = winningLine,
                        playerSymbol = playerSymbol,
                        gameMode = gameMode,
                        palette = palette
                    )

                    // Unified Playboard container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .widthIn(max = 380.dp)
                            .onGloballyPositioned { coordinates ->
                                boardWidth = coordinates.size.width.toFloat()
                                boardHeight = coordinates.size.height.toFloat()
                            }
                    ) {
                        TicTacToeGrid(
                            board = board,
                            winningLine = winningLine,
                            isGameOver = isGameOver,
                            palette = palette,
                            onCellClick = { index ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.selectCell(index)
                            }
                        )

                        // Confetti effects draw
                        if (confettiList.isNotEmpty()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                confettiList.forEach { sparkle ->
                                    drawCircle(
                                        color = sparkle.color,
                                        radius = sparkle.size,
                                        center = Offset(sparkle.x, sparkle.y),
                                        alpha = sparkle.alpha
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.resetGame() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("reset_game_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.highlightColor),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "New Game")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("New Game", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetStats() },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("reset_stats_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = borderStrokeForPalette(palette)
                        ) {
                            Text("Reset Stats", color = Color.White)
                        }
                    }

                    ModeSelectorCard(
                        gameMode = gameMode,
                        onModeSelect = { viewModel.setGameMode(it) },
                        palette = palette
                    )

                    if (gameMode == GameMode.VS_AI) {
                        AiControlsCard(
                            aiDifficulty = aiDifficulty,
                            playerSymbol = playerSymbol,
                            whoGoesFirst = whoGoesFirst,
                            onDiffSelect = { viewModel.setAiDifficulty(it) },
                            onSymbolSelect = { viewModel.setPlayerSymbol(it) },
                            onFirstSelect = { viewModel.setWhoGoesFirst(it) },
                            palette = palette
                        )
                    }

                    StatsCard(stats = stats, gameMode = gameMode, palette = palette)
                }
            }
        }
    }
}

@Composable
fun borderStrokeForPalette(palette: CustomThemePalette): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(1.dp, palette.strokeColor)
}

// Compact Game Header with Custom themes & Quick options
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameHeaderCompact(
    gameTheme: GameTheme,
    soundOn: Boolean,
    onThemeToggle: () -> Unit,
    onSoundToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Tic Tac Toe",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Dynamic Cosmic Arena",
                fontSize = 12.sp,
                color = Color.LightGray.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Theme toggle
            val tooltipThemeState = rememberTooltipState()
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltipContainer {
                        Text("Switch Theme (${gameTheme.name.replace("_", " ")})")
                    }
                },
                state = tooltipThemeState
            ) {
                IconButton(
                    onClick = onThemeToggle,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Palette,
                        contentDescription = "Change Theme",
                        tint = Color.White
                    )
                }
            }

            // Sound Toggle
            val tooltipSoundState = rememberTooltipState()
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltipContainer {
                        Text(if (soundOn) "Mute Game Sounds" else "Enable Game Sounds")
                    }
                },
                state = tooltipSoundState
            ) {
                IconButton(
                    onClick = onSoundToggle,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.08f), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = if (soundOn) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                        contentDescription = "Toggle SFX",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// Plain tooltip layout helper
@Composable
fun PlainTooltipContainer(content: @Composable () -> Unit) {
    Surface(
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.padding(4.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            content()
        }
    }
}

// Turn status banner showing glowing notifications
@Composable
fun TurnIndicatorBanner(
    activePlayer: PlayerType,
    isAiThinking: Boolean,
    isGameOver: Boolean,
    isDraw: Boolean,
    winningLine: List<Int>?,
    playerSymbol: PlayerType,
    gameMode: GameMode,
    palette: CustomThemePalette
) {
    val activeColor by animateColorAsState(
        targetValue = if (activePlayer == PlayerType.X) palette.xColor else palette.oColor,
        animationSpec = tween(durationMillis = 300)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("status_banner"),
        colors = CardDefaults.cardColors(containerColor = palette.panelBg),
        shape = RoundedCornerShape(16.dp),
        border = borderStrokeForPalette(palette)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val bannerTitle = when {
                    isDraw -> "No Moves Left"
                    isGameOver && winningLine != null -> "Match Complete!"
                    isAiThinking -> "AI Engine"
                    else -> "Active Game"
                }

                val bannerMsg = when {
                    isDraw -> "Game is a Draw!"
                    isGameOver && winningLine != null -> {
                        val winner = if (activePlayer == PlayerType.X) "X" else "O"
                        val modelText = if (gameMode == GameMode.VS_AI) {
                            val winnerSymbol = activePlayer
                            if (winnerSymbol == playerSymbol) "You Won the Round!" else "AI Won. Try Again!"
                        } else {
                            "Player $winner Won!"
                        }
                        modelText
                    }
                    isAiThinking -> "Thinking of the perfect move..."
                    else -> {
                        val nameStr = if (gameMode == GameMode.VS_AI) {
                            if (activePlayer == playerSymbol) "Your Turn (Player)" else "AI Turn"
                        } else {
                            "Player ${activePlayer.name}'s Turn"
                        }
                        nameStr
                    }
                }

                Text(
                    text = bannerTitle,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = bannerMsg,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Glow marker showing current symbol identity
            if (!isGameOver && !isDraw) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            if (activePlayer == PlayerType.X) palette.xGlow else palette.oGlow,
                            CircleShape
                        )
                        .border(1.5.dp, activeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = activePlayer.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = activeColor
                    )
                }
            } else if (isGameOver && winningLine != null) {
                val winnerSymbol = if (activePlayer == PlayerType.X) "X" else "O"
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(palette.highlightColor.copy(alpha = 0.2f), CircleShape)
                        .border(1.5.dp, palette.highlightColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🏆",
                        fontSize = 18.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🤝",
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

// Beautiful vector drawing 3x3 Grid
@Composable
fun TicTacToeGrid(
    board: List<PlayerType?>,
    winningLine: List<Int>?,
    isGameOver: Boolean,
    palette: CustomThemePalette,
    onCellClick: (Int) -> Unit
) {
    // Draw grid canvas backgrounds and items
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .border(2.dp, palette.strokeColor, RoundedCornerShape(20.dp))
            .testTag("tic_tac_toe_board")
    ) {
        // Step 1: Draw clean, high-contrast grid lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Vertical partition lines
            drawLine(
                color = palette.strokeColor,
                start = Offset(width / 3f, 15.dp.toPx()),
                end = Offset(width / 3f, height - 15.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.strokeColor,
                start = Offset(2f * width / 3f, 15.dp.toPx()),
                end = Offset(2f * width / 3f, height - 15.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Horizontal partition lines
            drawLine(
                color = palette.strokeColor,
                start = Offset(15.dp.toPx(), height / 3f),
                end = Offset(width - 15.dp.toPx(), height / 3f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.strokeColor,
                start = Offset(15.dp.toPx(), 2f * height / 3f),
                end = Offset(width - 15.dp.toPx(), 2f * height / 3f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Step 2: Render cells
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        val state = board[index]

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    if (state == null && !isGameOver) {
                                        onCellClick(index)
                                    }
                                }
                                .testTag("cell_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedSymbol(player = state, palette = palette)
                        }
                    }
                }
            }
        }

        // Step 3: Draw animate winning stripe overlay
        winningLine?.let { line ->
            var width by remember { mutableStateOf(0f) }
            var height by remember { mutableStateOf(0f) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coordinates ->
                        width = coordinates.size.width.toFloat()
                        height = coordinates.size.height.toFloat()
                    }
            ) {
                if (width > 0 && height > 0) {
                    val startCell = line.first()
                    val endCell = line.last()

                    val startX = (startCell % 3 + 0.5f) * (width / 3f)
                    val startY = (startCell / 3 + 0.5f) * (height / 3f)

                    val endX = (endCell % 3 + 0.5f) * (width / 3f)
                    val endY = (endCell / 3 + 0.5f) * (height / 3f)

                    // Line drawing progress animation
                    val drawProgress = remember { Animatable(0f) }
                    LaunchedEffect(line) {
                        drawProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
                        )
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val currentX = startX + (endX - startX) * drawProgress.value
                        val currentY = startY + (endY - startY) * drawProgress.value

                        // Draw Glow Line
                        drawLine(
                            color = palette.highlightColor.copy(alpha = 0.4f),
                            start = Offset(startX, startY),
                            end = Offset(currentX, currentY),
                            strokeWidth = 14.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        // Draw Central Laser Line
                        drawLine(
                            color = Color.White,
                            start = Offset(startX, startY),
                            end = Offset(currentX, currentY),
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

// High fidelity glowing X and O symbol drawer
@Composable
fun AnimatedSymbol(player: PlayerType?, palette: CustomThemePalette) {
    AnimatedVisibility(
        visible = player != null,
        enter = scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(),
        exit = scaleOut() + fadeOut()
    ) {
        if (player != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                val sizeVal = size.width
                val padding = sizeVal * 0.18f

                if (player == PlayerType.X) {
                    // X Drawing
                    // Outer glow layer
                    drawLine(
                        color = palette.xGlow,
                        start = Offset(padding, padding),
                        end = Offset(sizeVal - padding, sizeVal - padding),
                        strokeWidth = 18.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = palette.xGlow,
                        start = Offset(sizeVal - padding, padding),
                        end = Offset(padding, sizeVal - padding),
                        strokeWidth = 18.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Foreground crisp neon layer
                    drawLine(
                        color = palette.xColor,
                        start = Offset(padding, padding),
                        end = Offset(sizeVal - padding, sizeVal - padding),
                        strokeWidth = 8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = palette.xColor,
                        start = Offset(sizeVal - padding, padding),
                        end = Offset(padding, sizeVal - padding),
                        strokeWidth = 8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else {
                    // O Drawing
                    val radius = (sizeVal / 2f) - padding
                    val centerOffset = Offset(sizeVal / 2f, sizeVal / 2f)

                    // Outer glow circles
                    drawCircle(
                        color = palette.oGlow,
                        center = centerOffset,
                        radius = radius,
                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Foreground crisp neon circles
                    drawCircle(
                        color = palette.oColor,
                        center = centerOffset,
                        radius = radius,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

// Side-by-side Reset Buttons row (Wide layouts support)
@Composable
fun ResetButtonsRow(
    onResetGame: () -> Unit,
    onResetStats: () -> Unit,
    palette: CustomThemePalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onResetGame,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.highlightColor),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null, sizeChangeModifier())
            Spacer(modifier = Modifier.width(6.dp))
            Text("New Game", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onResetStats,
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = borderStrokeForPalette(palette)
        ) {
            Text("Reset Stats", color = Color.White, fontWeight = FontWeight.Medium)
        }
    }
}

private fun sizeChangeModifier() = Modifier.size(18.dp)

// Mode Selection Segmented block
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModeSelectorCard(
    gameMode: GameMode,
    onModeSelect: (GameMode) -> Unit,
    palette: CustomThemePalette
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(16.dp),
        border = borderStrokeForPalette(palette)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "GAME MODE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.5f),
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Game Mode 1: AI Player
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (gameMode == GameMode.VS_AI) palette.highlightColor else Color.White.copy(
                                alpha = 0.04f
                            )
                        )
                        .clickable { onModeSelect(GameMode.VS_AI) }
                        .padding(vertical = 12.dp, horizontal = 14.dp)
                        .testTag("mode_vs_ai"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Computer,
                            contentDescription = null,
                            tint = if (gameMode == GameMode.VS_AI) Color.White else Color.LightGray.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Play AI",
                            fontWeight = FontWeight.Bold,
                            color = if (gameMode == GameMode.VS_AI) Color.White else Color.LightGray
                        )
                    }
                }

                // Game Mode 2: Multi Pass-Play
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (gameMode == GameMode.PASS_PLAY) palette.highlightColor else Color.White.copy(
                                alpha = 0.04f
                            )
                        )
                        .clickable { onModeSelect(GameMode.PASS_PLAY) }
                        .padding(vertical = 12.dp, horizontal = 14.dp)
                        .testTag("mode_pass_play"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = null,
                            tint = if (gameMode == GameMode.PASS_PLAY) Color.White else Color.LightGray.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pass & Play",
                            fontWeight = FontWeight.Bold,
                            color = if (gameMode == GameMode.PASS_PLAY) Color.White else Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

// Complex AI Config Section
@Composable
fun AiControlsCard(
    aiDifficulty: Difficulty,
    playerSymbol: PlayerType,
    whoGoesFirst: WhoGoesFirst,
    onDiffSelect: (Difficulty) -> Unit,
    onSymbolSelect: (PlayerType) -> Unit,
    onFirstSelect: (WhoGoesFirst) -> Unit,
    palette: CustomThemePalette
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(16.dp),
        border = borderStrokeForPalette(palette)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "AI ENGINE PARAMETERS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.5f),
                letterSpacing = 1.sp
            )

            // Difficulty Level Controls
            Column {
                Text(
                    text = "Difficulty Level",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = aiDifficulty == diff
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) palette.highlightColor.copy(alpha = 0.25f) else Color.White.copy(
                                        alpha = 0.03f
                                    )
                                )
                                .border(
                                    1.dp,
                                    if (selected) palette.highlightColor else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onDiffSelect(diff) }
                                .padding(vertical = 8.dp)
                                .testTag("diff_${diff.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = diff.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color.LightGray.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Symbol Setup Card Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Let player pick X or O
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your Identity",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(PlayerType.X, PlayerType.O).forEach { sym ->
                            val selected = playerSymbol == sym
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) {
                                            if (sym == PlayerType.X) palette.xGlow else palette.oGlow
                                        } else {
                                            Color.White.copy(alpha = 0.03f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) {
                                            if (sym == PlayerType.X) palette.xColor else palette.oColor
                                        } else {
                                            Color.Transparent
                                        },
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onSymbolSelect(sym) }
                                    .padding(vertical = 8.dp)
                                    .testTag("symbol_${sym.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sym.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (sym == PlayerType.X) palette.xColor else palette.oColor
                                )
                            }
                        }
                    }
                }

                // Choose who opens round first
                Column(modifier = Modifier.weight(1.3f)) {
                    Text(
                        text = "First Player",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(WhoGoesFirst.PLAYER, WhoGoesFirst.AI, WhoGoesFirst.RANDOM).forEach { goFirst ->
                            val selected = whoGoesFirst == goFirst
                            val label = when (goFirst) {
                                WhoGoesFirst.PLAYER -> "You"
                                WhoGoesFirst.AI -> "AI"
                                WhoGoesFirst.RANDOM -> "Mix"
                                WhoGoesFirst.ALTERNATE -> "Alt"
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) palette.highlightColor.copy(alpha = 0.25f) else Color.White.copy(
                                            alpha = 0.03f
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) palette.highlightColor else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onFirstSelect(goFirst) }
                                    .padding(vertical = 8.dp)
                                    .testTag("first_${goFirst.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Color.LightGray.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Gorgeous Persistent Stats Panel
@Composable
fun StatsCard(
    stats: com.example.tictactoe.MatchStats,
    gameMode: GameMode,
    palette: CustomThemePalette
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(16.dp),
        border = borderStrokeForPalette(palette)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIFETIME ARENA STATS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )

                // Winning streak badge
                if (gameMode == GameMode.VS_AI && stats.currentStreak > 0) {
                    Box(
                        modifier = Modifier
                            .background(palette.highlightColor.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .border(1.dp, palette.highlightColor, RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🔥 ${stats.currentStreak} Streak",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Stat columns grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMetricBox(
                    label = "X WINS",
                    value = stats.xWins.toString(),
                    color = palette.xColor,
                    modifier = Modifier.weight(1f)
                )

                StatMetricBox(
                    label = "TIES",
                    value = stats.ties.toString(),
                    color = Color.LightGray,
                    modifier = Modifier.weight(1f)
                )

                StatMetricBox(
                    label = "O WINS",
                    value = stats.oWins.toString(),
                    color = palette.oColor,
                    modifier = Modifier.weight(1f)
                )
            }

            if (gameMode == GameMode.VS_AI) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Longest Winning Streak",
                        fontSize = 12.sp,
                        color = Color.LightGray.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "${stats.longestStreak} wins",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                val totalGames = stats.xWins + stats.oWins + stats.ties
                val winRatio = if (totalGames > 0) {
                    // Estimate player success
                    val playerWins = stats.xWins // assuming default X
                    (playerWins.toFloat() / totalGames.toFloat() * 100).toInt()
                } else 0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Your win accuracy",
                        fontSize = 12.sp,
                        color = Color.LightGray.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$winRatio%",
                        fontSize = 12.sp,
                        color = palette.highlightColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Minimal statistic card element
@Composable
fun StatMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(10.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray.copy(alpha = 0.5f)
            )
        }
    }
}
