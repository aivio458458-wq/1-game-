package com.example.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.engine.KnowledgeBank
import com.example.engine.LevelSpec
import com.example.engine.MazeAndMemoryEngine
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold

private val brushColors = listOf(
    Color(0xFF2563EB), Color(0xFFFF5C7C), Color(0xFFFBBF24), Color(0xFF10B981),
    Color(0xFF8B5CF6), Color(0xFFF97316), Color(0xFF06B6D4), Color(0xFF1E293B),
)

private data class DrawStroke(val points: List<Offset>, val color: Color, val strokeWidth: Float)

@Composable
fun MagicDrawingGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val strokes = remember(spec.seed) { mutableStateListOf<DrawStroke>() }
    var activePoints by remember(spec.seed) { mutableStateOf<List<Offset>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(brushColors.first()) }
    var brushSize by remember { mutableFloatStateOf(16f) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CartoonCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            containerColor = Color.White,
            borderColor = Color(0xFFF472B6),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { pos -> activePoints = listOf(pos) },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints = activePoints + change.position
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    strokes.add(DrawStroke(activePoints, selectedColor, brushSize))
                                    activePoints = emptyList()
                                }
                            },
                        )
                    }
            ) {
                fun drawOne(points: List<Offset>, color: Color, width: Float) {
                    if (points.size < 2) {
                        points.firstOrNull()?.let { drawCircle(color, width / 2f, it) }
                        return
                    }
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                    }
                    drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                strokes.forEach { drawOne(it.points, it.color, it.strokeWidth) }
                drawOne(activePoints, selectedColor, brushSize)
            }
        }

        // Color Palette
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            brushColors.forEach { col ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(if (selectedColor == col) 4.dp else 2.dp, if (selectedColor == col) InkDeep else Color.White, CircleShape)
                        .clickable { soundEngine.playTap(); selectedColor = col }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Brush", style = MaterialTheme.typography.labelLarge, color = InkDeep)
            Slider(
                value = brushSize,
                onValueChange = { brushSize = it },
                valueRange = 8f..36f,
                modifier = Modifier.weight(1f),
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Cartoon3DButton(
                text = "Undo",
                color = SunshineGold,
                contentColor = InkDeep,
                enabled = strokes.isNotEmpty(),
                onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                modifier = Modifier.weight(1f),
            )
            Cartoon3DButton(
                text = "Clear",
                color = BerryCoral,
                enabled = strokes.isNotEmpty(),
                onClick = { strokes.clear() },
                modifier = Modifier.weight(1f),
            )
            Cartoon3DButton(
                text = "Done ⭐",
                color = MintEmerald,
                onClick = { onComplete(1, 1, 0, 250 + (strokes.size * 15).coerceAtMost(250)) },
                modifier = Modifier.weight(1.2f),
            )
        }
    }
}

@Composable
fun ColoringWorldGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val partNames = listOf("Sky", "Sun", "Roof", "Walls", "Door", "Grass")
    val fills = remember(spec.seed) { mutableStateListOf(*Array(6) { Color(0xFFF1F5F9) }) }
    var selectedColor by remember { mutableStateOf(brushColors[2]) }
    val coloredCount = fills.count { it != Color(0xFFF1F5F9) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tap parts below to paint your cartoon house! ($coloredCount/6)", style = MaterialTheme.typography.titleMedium, color = InkDeep)

        CartoonCard(containerColor = CardWhite, borderColor = Color(0xFFF472B6)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                partNames.chunked(3).forEachIndexed { rIdx, row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { cIdx, label ->
                            val idx = rIdx * 3 + cIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(fills[idx])
                                    .border(2.dp, InkDeep.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                    .clickable {
                                        soundEngine.playTap()
                                        fills[idx] = selectedColor
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label, style = MaterialTheme.typography.titleSmall, color = InkDeep)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            brushColors.forEach { col ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(col)
                        .border(if (selectedColor == col) 4.dp else 2.dp, if (selectedColor == col) InkDeep else Color.White, CircleShape)
                        .clickable { soundEngine.playTap(); selectedColor = col }
                )
            }
        }

        Cartoon3DButton(
            text = "Finish Art!",
            leadingEmoji = "🎉",
            color = MintEmerald,
            onClick = { onComplete(coloredCount.coerceAtLeast(1), 6, if (coloredCount >= 4) 0 else 2, 100 + coloredCount * 50) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun ShapeDesignerGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val shapes = listOf("🔺", "🟦", "🟡", "🟢", "⭐", "💎", "❤️", "🌙")
    val grid = remember(spec.seed) { mutableStateListOf(*Array(16) { "" }) }
    var activeShape by remember { mutableStateOf(shapes.first()) }
    val filled = grid.count { it.isNotEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Pick a shape & tap tiles to design!", style = MaterialTheme.typography.titleMedium, color = InkDeep)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            shapes.forEach { sh ->
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (activeShape == sh) SkyRoyal else CardWhite)
                        .border(2.dp, if (activeShape == sh) Color.White else SkyRoyal.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .clickable { soundEngine.playTap(); activeShape = sh },
                    contentAlignment = Alignment.Center,
                ) { Text(sh, fontSize = 24.sp) }
            }
        }

        CartoonCard(containerColor = CardWhite) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until 4) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 4) {
                            val idx = r * 4 + c
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF0F9FF))
                                    .border(1.5.dp, Color(0xFFBAE6FD), RoundedCornerShape(14.dp))
                                    .clickable {
                                        soundEngine.playTap()
                                        grid[idx] = if (grid[idx] == activeShape) "" else activeShape
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(grid[idx], fontSize = 28.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Cartoon3DButton("Clear", color = BerryCoral, onClick = { for (i in grid.indices) grid[i] = "" }, modifier = Modifier.weight(1f))
            Cartoon3DButton("Save ⭐", color = MintEmerald, onClick = { onComplete(1, 1, 0, 150 + filled * 20) }, modifier = Modifier.weight(1.3f))
        }
    }
}

@Composable
fun PatternMakerGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val rounds = remember(spec.seed) { MazeAndMemoryEngine.generatePatterns(spec) }
    var idx by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }
    val round = rounds.getOrNull(idx) ?: return

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CartoonCard(containerColor = CardWhite, borderColor = SunshineGold) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pattern ${idx + 1} of ${rounds.size}", style = MaterialTheme.typography.labelMedium, color = SkyRoyal)
                Spacer(Modifier.height(10.dp))
                Text("What comes next?", style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    round.sequence.forEach { sym ->
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(2.dp, Color(0xFFCBD5E1), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) { Text(sym, fontSize = 26.sp) }
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(2.dp, SunshineGold, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) { Text("❓", fontSize = 24.sp) }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            round.choices.forEach { choice ->
                Cartoon3DButton(
                    text = choice,
                    color = SkyRoyal,
                    onClick = {
                        if (choice == round.expectedNext) {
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
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text("Find the repeating rhythm!", style = MaterialTheme.typography.bodyMedium, color = InkMuted, textAlign = TextAlign.Center)
    }
}

@Composable
fun EmojiArtGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val palette = KnowledgeBank.emojiArtPalette
    val board = remember(spec.seed) { mutableStateListOf(*Array(25) { "⬜" }) }
    var activeEmoji by remember { mutableStateOf(palette.first()) }
    val painted = board.count { it != "⬜" }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tap squares to create Emoji Art!", style = MaterialTheme.typography.titleMedium, color = InkDeep)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            palette.forEach { emo ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (activeEmoji == emo) SunshineGold else CardWhite)
                        .border(2.dp, if (activeEmoji == emo) InkDeep else Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                        .clickable { soundEngine.playTap(); activeEmoji = emo },
                    contentAlignment = Alignment.Center,
                ) { Text(emo, fontSize = 22.sp) }
            }
        }

        CartoonCard(containerColor = CardWhite) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0 until 5) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0 until 5) {
                            val idx = r * 5 + c
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .clickable {
                                        soundEngine.playTap()
                                        board[idx] = activeEmoji
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(board[idx], fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Cartoon3DButton("Reset", color = BerryCoral, onClick = { for (i in board.indices) board[i] = "⬜" }, modifier = Modifier.weight(1f))
            Cartoon3DButton("Done ⭐", color = MintEmerald, onClick = { onComplete(1, 1, 0, 150 + painted * 15) }, modifier = Modifier.weight(1.3f))
        }
    }
}
