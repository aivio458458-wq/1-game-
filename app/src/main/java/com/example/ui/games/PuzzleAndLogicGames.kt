package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.engine.LevelSpec
import com.example.engine.MazeAndMemoryEngine
import com.example.engine.QuestionGenerator
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GrapePop
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.Tangerine
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun MemoryMatchGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val initialDeck = remember(spec.seed) { MazeAndMemoryEngine.generateMemoryDeck(spec) }
    val cards = remember(spec.seed) { mutableStateListOf(*initialDeck.toTypedArray()) }
    var firstFlipped by remember(spec.seed) { mutableStateOf<Int?>(null) }
    var secondFlipped by remember(spec.seed) { mutableStateOf<Int?>(null) }
    var checking by remember(spec.seed) { mutableStateOf(false) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var matchedPairs by remember(spec.seed) { mutableIntStateOf(0) }
    val totalPairs = initialDeck.size / 2
    val cols = if (initialDeck.size <= 8) 4 else 4

    LaunchedEffect(checking, firstFlipped, secondFlipped) {
        if (!checking || firstFlipped == null || secondFlipped == null) return@LaunchedEffect
        val a = firstFlipped!!
        val b = secondFlipped!!
        if (cards[a].pairKey == cards[b].pairKey) {
            soundEngine.playCorrect()
            cards[a] = cards[a].copy(isMatched = true)
            cards[b] = cards[b].copy(isMatched = true)
            matchedPairs++
            onProgressChange(matchedPairs, totalPairs, matchedPairs * 120)
            firstFlipped = null
            secondFlipped = null
            checking = false
            if (matchedPairs == totalPairs) {
                delay(400L)
                onComplete(totalPairs, totalPairs, mistakes, matchedPairs * 120 + (maxOf(0, 10 - mistakes) * 20))
            }
        } else {
            soundEngine.playWrong()
            mistakes++
            delay(700L)
            cards[a] = cards[a].copy(isFlipped = false)
            cards[b] = cards[b].copy(isFlipped = false)
            firstFlipped = null
            secondFlipped = null
            checking = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CartoonCard(containerColor = CardWhite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Matched: $matchedPairs / $totalPairs", style = MaterialTheme.typography.titleMedium, color = SkyRoyal)
                Text("Flips missed: $mistakes", style = MaterialTheme.typography.labelLarge, color = InkMuted)
            }
        }

        cards.chunked(cols).forEachIndexed { rIdx, row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { cIdx, card ->
                    val index = rIdx * cols + cIdx
                    val faceUp = card.isFlipped || card.isMatched
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.92f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                when {
                                    card.isMatched -> Color(0xFFDCFCE7)
                                    faceUp -> CardWhite
                                    else -> GrapePop
                                }
                            )
                            .border(
                                2.5.dp,
                                when {
                                    card.isMatched -> MintEmerald
                                    faceUp -> SkyRoyal
                                    else -> Color.White
                                },
                                RoundedCornerShape(18.dp),
                            )
                            .clickable(enabled = !faceUp && !checking) {
                                soundEngine.playTap()
                                cards[index] = card.copy(isFlipped = true)
                                if (firstFlipped == null) {
                                    firstFlipped = index
                                } else {
                                    secondFlipped = index
                                    checking = true
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (faceUp) card.display else "❓",
                            fontSize = if (faceUp) 30.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDeep,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MazeGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val maze = remember(spec.seed) { MazeAndMemoryEngine.generateMaze(spec) }
    var row by remember(spec.seed) { mutableIntStateOf(maze.startRow) }
    var col by remember(spec.seed) { mutableIntStateOf(maze.startCol) }
    var steps by remember(spec.seed) { mutableIntStateOf(0) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    fun move(dr: Int, dc: Int) {
        val walls = maze.walls[row][col]
        val blocked = when {
            dr == -1 -> (walls and MazeAndMemoryEngine.WALL_NORTH) != 0
            dc == 1 -> (walls and MazeAndMemoryEngine.WALL_EAST) != 0
            dr == 1 -> (walls and MazeAndMemoryEngine.WALL_SOUTH) != 0
            dc == -1 -> (walls and MazeAndMemoryEngine.WALL_WEST) != 0
            else -> true
        }
        if (blocked) {
            soundEngine.playWrong()
            return
        }
        val nr = (row + dr).coerceIn(0, maze.rows - 1)
        val nc = (col + dc).coerceIn(0, maze.cols - 1)
        row = nr
        col = nc
        steps++
        soundEngine.playTap()
        val distProgress = (row + col).coerceAtMost(maze.rows + maze.cols - 2)
        onProgressChange(distProgress, maze.rows + maze.cols - 2, steps * 10)
        if (row == maze.goalRow && col == maze.goalCol) {
            val best = (maze.rows * 3).coerceAtLeast(10)
            val mistakes = if (steps <= best) 0 else if (steps <= best + 10) 2 else 4
            onComplete(1, 1, mistakes, maxOf(150, 600 - steps * 8))
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Guide Sunny 🦉 to the ⭐! Steps: $steps",
            style = MaterialTheme.typography.titleMedium,
            color = InkDeep,
        )

        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            containerColor = Color(0xFFF0F9FF),
            borderColor = SkyRoyal,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .pointerInput(row, col) {
                        detectDragGestures(
                            onDragStart = { dragX = 0f; dragY = 0f },
                            onDrag = { _, dragAmount -> dragX += dragAmount.x; dragY += dragAmount.y },
                            onDragEnd = {
                                if (abs(dragX) > abs(dragY) && abs(dragX) > 28f) {
                                    move(0, if (dragX > 0) 1 else -1)
                                } else if (abs(dragY) > 28f) {
                                    move(if (dragY > 0) 1 else -1, 0)
                                }
                            },
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cellW = size.width / maze.cols
                    val cellH = size.height / maze.rows
                    val wallColor = Color(0xFF1E3A8A)
                    val strokeW = 7f

                    // Highlight goal tile
                    drawCircle(
                        color = SunshineGold.copy(alpha = 0.45f),
                        radius = minOf(cellW, cellH) * 0.42f,
                        center = Offset((maze.goalCol + 0.5f) * cellW, (maze.goalRow + 0.5f) * cellH),
                    )
                    drawCircle(
                        color = SunshineGold,
                        radius = minOf(cellW, cellH) * 0.24f,
                        center = Offset((maze.goalCol + 0.5f) * cellW, (maze.goalRow + 0.5f) * cellH),
                    )

                    // Draw maze walls
                    for (r in 0 until maze.rows) {
                        for (c in 0 until maze.cols) {
                            val x = c * cellW
                            val y = r * cellH
                            val w = maze.walls[r][c]
                            if ((w and MazeAndMemoryEngine.WALL_NORTH) != 0)
                                drawLine(wallColor, Offset(x, y), Offset(x + cellW, y), strokeW, StrokeCap.Round)
                            if ((w and MazeAndMemoryEngine.WALL_EAST) != 0)
                                drawLine(wallColor, Offset(x + cellW, y), Offset(x + cellW, y + cellH), strokeW, StrokeCap.Round)
                            if ((w and MazeAndMemoryEngine.WALL_SOUTH) != 0)
                                drawLine(wallColor, Offset(x, y + cellH), Offset(x + cellW, y + cellH), strokeW, StrokeCap.Round)
                            if ((w and MazeAndMemoryEngine.WALL_WEST) != 0)
                                drawLine(wallColor, Offset(x, y), Offset(x, y + cellH), strokeW, StrokeCap.Round)
                        }
                    }

                    // Player avatar dot
                    val px = (col + 0.5f) * cellW
                    val py = (row + 0.5f) * cellH
                    drawCircle(color = Color.White, radius = minOf(cellW, cellH) * 0.34f, center = Offset(px, py))
                    drawCircle(color = BerryCoral, radius = minOf(cellW, cellH) * 0.27f, center = Offset(px, py))
                    drawCircle(color = Color.White.copy(alpha = 0.8f), radius = minOf(cellW, cellH) * 0.08f, center = Offset(px - 6f, py - 6f))
                }
            }
        }

        // Large kid-friendly D-pad controls
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DPadButton(Icons.Rounded.KeyboardArrowUp, "Move up") { move(-1, 0) }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                DPadButton(Icons.Rounded.KeyboardArrowLeft, "Move left") { move(0, -1) }
                DPadButton(Icons.Rounded.KeyboardArrowDown, "Move down") { move(1, 0) }
                DPadButton(Icons.Rounded.KeyboardArrowRight, "Move right") { move(0, 1) }
            }
        }
    }
}

@Composable
private fun DPadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = SkyRoyal,
        shadowElevation = 4.dp,
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
            Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(34.dp))
        }
    }
}

@Composable
fun SmartSorterGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val round = remember(spec.seed) { QuestionGenerator.generateSortRound(spec) }
    var idx by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }
    var msg by remember(spec.seed, idx) { mutableStateOf("Tap the basket where it belongs!") }

    val item = round.items.getOrNull(idx) ?: return

    fun pick(choseFirst: Boolean) {
        if (choseFirst == item.belongsToFirst) {
            soundEngine.playCorrect()
            score += spec.targetScorePerItem
            val next = idx + 1
            onProgressChange(next, round.items.size, score)
            if (next >= round.items.size) {
                onComplete(round.items.size, round.items.size, mistakes, score)
            } else {
                idx = next
                msg = "Awesome sort! Keep going ⭐"
            }
        } else {
            soundEngine.playWrong()
            mistakes++
            msg = "Oops! Try the other basket!"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CartoonCard(containerColor = CardWhite, borderColor = SunshineGold) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Item ${idx + 1} of ${round.items.size}", style = MaterialTheme.typography.labelMedium, color = SkyRoyal)
                Spacer(Modifier.height(10.dp))
                Text(item.emoji, fontSize = 68.sp)
                Spacer(Modifier.height(8.dp))
                Text(item.label, style = MaterialTheme.typography.headlineLarge, color = InkDeep)
                Spacer(Modifier.height(6.dp))
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = InkMuted, textAlign = TextAlign.Center)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cartoon3DButton(
                text = round.firstLabel,
                leadingEmoji = round.firstEmoji,
                color = MintEmerald,
                onClick = { pick(true) },
                modifier = Modifier.weight(1f),
            )
            Cartoon3DButton(
                text = round.secondLabel,
                leadingEmoji = round.secondEmoji,
                color = Tangerine,
                onClick = { pick(false) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun SpotDifferenceGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val rounds = remember(spec.seed) { MazeAndMemoryEngine.generateSpotDifference(spec) }
    var idx by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }

    val round = rounds.getOrNull(idx) ?: return

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Spot the Odd One! (${idx + 1}/${rounds.size})",
            style = MaterialTheme.typography.headlineMedium,
            color = InkDeep,
        )
        CartoonCard(containerColor = CardWhite, borderColor = GrapePop.copy(alpha = 0.4f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (r in 0 until round.rows) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until round.cols) {
                            val cellIndex = r * round.cols + c
                            val isOdd = cellIndex == round.oddIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (isOdd) {
                                            soundEngine.playCorrect()
                                            score += spec.targetScorePerItem
                                            val next = idx + 1
                                            onProgressChange(next, rounds.size, score)
                                            if (next >= rounds.size) {
                                                onComplete(rounds.size, rounds.size, mistakes, score)
                                            } else {
                                                idx = next
                                            }
                                        } else {
                                            soundEngine.playWrong()
                                            mistakes++
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (isOdd) round.oddEmoji else round.mainEmoji, fontSize = 30.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
