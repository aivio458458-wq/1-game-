package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.engine.LevelSpec
import com.example.engine.QuestionGenerator
import com.example.engine.SeededRandom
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
import com.example.ui.theme.SunshineLight
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBuilderGameView(
    spec: LevelSpec,
    isMissingLetterMode: Boolean,
    hintRequestedToken: Int,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val puzzles = remember(spec.seed) { QuestionGenerator.generateWordPuzzles(spec) }
    var idx by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var showHint by remember(spec.seed, idx) { mutableStateOf(false) }
    var statusText by remember(spec.seed, idx) { mutableStateOf<String?>(null) }
    var isRight by remember(spec.seed, idx) { mutableStateOf(false) }

    val pickedIndices = remember(spec.seed, idx) { mutableStateListOf<Int>() }

    LaunchedEffect(hintRequestedToken) {
        if (hintRequestedToken > 0) showHint = true
    }

    val puzzle = puzzles.getOrNull(idx) ?: return

    LaunchedEffect(isRight, idx) {
        if (isRight) {
            delay(750L)
            val next = idx + 1
            if (next >= puzzles.size) {
                onComplete(puzzles.size, puzzles.size, mistakes, score)
            } else {
                idx = next
                onProgressChange(next, puzzles.size, score)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CartoonCard(containerColor = CardWhite, borderColor = Color(0xFFFBCFE8)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Word ${idx + 1} of ${puzzles.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BerryCoral,
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SunshineLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(puzzle.emoji, fontSize = 44.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = puzzle.clue,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDeep,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))

                // Word Display Slots
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isMissingLetterMode) {
                        puzzle.targetWord.forEachIndexed { pos, ch ->
                            val isBlank = pos == puzzle.missingIndex && !isRight
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isBlank) SunshineLight else Color(0xFFDBEAFE))
                                    .border(
                                        2.dp,
                                        if (isBlank) SunshineGold else SkyRoyal,
                                        RoundedCornerShape(14.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isBlank) "?" else ch.toString(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isBlank) BerryCoral else InkDeep,
                                )
                            }
                        }
                    } else {
                        for (pos in puzzle.targetWord.indices) {
                            val letter = pickedIndices.getOrNull(pos)?.let { puzzle.scrambledLetters[it].toString() } ?: ""
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (letter.isNotEmpty()) Color(0xFFDCFCE7) else Color(0xFFF1F5F9))
                                    .border(
                                        2.dp,
                                        if (letter.isNotEmpty()) MintEmerald else Color(0xFFCBD5E1),
                                        RoundedCornerShape(14.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(letter, style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showHint) {
                    Text(
                        text = if (isMissingLetterMode) {
                            "💡 Look closely for the letter '${puzzle.targetWord[puzzle.missingIndex]}'!"
                        } else {
                            "💡 The word starts with '${puzzle.targetWord.first()}' and ends with '${puzzle.targetWord.last()}'."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }

        if (isMissingLetterMode) {
            val expected = puzzle.targetWord[puzzle.missingIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                puzzle.missingChoices.forEach { choice ->
                    Cartoon3DButton(
                        text = choice.toString(),
                        color = if (isRight && choice == expected) MintEmerald else SkyRoyal,
                        onClick = {
                            if (isRight) return@Cartoon3DButton
                            if (choice == expected) {
                                soundEngine.playCorrect()
                                isRight = true
                                score += spec.targetScorePerItem
                                statusText = "Great spelling! ${puzzle.targetWord} ⭐"
                                onProgressChange(idx + 1, puzzles.size, score)
                            } else {
                                soundEngine.playWrong()
                                mistakes++
                                statusText = "Try a different letter!"
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            // Scrambled Letter Tiles
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                puzzle.scrambledLetters.forEachIndexed { tileIdx, ch ->
                    val used = pickedIndices.contains(tileIdx)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (used) Color(0xFFE2E8F0) else GrapePop)
                            .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                            .clickable(enabled = !used && !isRight) {
                                soundEngine.playTap()
                                pickedIndices.add(tileIdx)
                                if (pickedIndices.size == puzzle.targetWord.length) {
                                    val built = pickedIndices.joinToString("") { puzzle.scrambledLetters[it].toString() }
                                    if (built == puzzle.targetWord) {
                                        soundEngine.playCorrect()
                                        isRight = true
                                        score += spec.targetScorePerItem
                                        statusText = "Woohoo! You built ${puzzle.targetWord}! ⭐"
                                        onProgressChange(idx + 1, puzzles.size, score)
                                    } else {
                                        soundEngine.playWrong()
                                        mistakes++
                                        statusText = "Not quite \"$built\". Tap Clear to try again!"
                                        pickedIndices.clear()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ch.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (used) Color(0xFF94A3B8) else Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Cartoon3DButton(
                    text = "Undo",
                    color = SunshineGold,
                    contentColor = InkDeep,
                    enabled = pickedIndices.isNotEmpty() && !isRight,
                    onClick = { if (pickedIndices.isNotEmpty()) pickedIndices.removeAt(pickedIndices.lastIndex) },
                    modifier = Modifier.weight(1f),
                )
                Cartoon3DButton(
                    text = "Clear",
                    color = BerryCoral,
                    enabled = pickedIndices.isNotEmpty() && !isRight,
                    onClick = { pickedIndices.clear() },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (statusText != null) {
            Text(
                text = statusText!!,
                style = MaterialTheme.typography.titleSmall,
                color = if (isRight) MintEmerald else BerryCoral,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun StoryReaderGameView(
    spec: LevelSpec,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val stories = remember(spec.seed) { QuestionGenerator.generateStories(spec) }
    var storyIdx by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var answeredRight by remember(spec.seed, storyIdx) { mutableStateOf(false) }
    var wrongPicked by remember(spec.seed, storyIdx) { mutableStateOf<String?>(null) }

    val story = stories.getOrNull(storyIdx) ?: return
    val shuffledChoices = remember(spec.seed, storyIdx) {
        SeededRandom(SeededRandom.hashSeed(spec.seed, "story", storyIdx))
            .shuffled(story.distractors.take(3) + story.answer)
    }

    LaunchedEffect(answeredRight, storyIdx) {
        if (answeredRight) {
            delay(1100L)
            val next = storyIdx + 1
            if (next >= stories.size) {
                onComplete(stories.size, stories.size, mistakes, score)
            } else {
                storyIdx = next
                onProgressChange(next, stories.size, score)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CartoonCard(containerColor = Color(0xFFFFFBEB), borderColor = SunshineGold) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(story.emoji, fontSize = 36.sp)
                    Column {
                        Text("Story ${storyIdx + 1} of ${stories.size}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD97706))
                        Text(story.title, style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                    }
                }
                story.paragraphs.forEach { para ->
                    Text(para, style = MaterialTheme.typography.bodyLarge, color = InkDeep)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(12.dp),
                ) {
                    Text("✨ Moral: ${story.moralOrFact}", style = MaterialTheme.typography.bodyMedium, color = SkyRoyal)
                }
            }
        }

        Text(story.question, style = MaterialTheme.typography.titleLarge, color = InkDeep)

        shuffledChoices.forEach { option ->
            val isCorrect = option == story.answer
            val color = when {
                answeredRight && isCorrect -> MintEmerald
                wrongPicked == option -> BerryCoral
                else -> SkyRoyal
            }
            Cartoon3DButton(
                text = option,
                color = color,
                onClick = {
                    if (answeredRight) return@Cartoon3DButton
                    if (isCorrect) {
                        soundEngine.playCorrect()
                        answeredRight = true
                        score += spec.targetScorePerItem + 50
                        onProgressChange(storyIdx + 1, stories.size, score)
                    } else {
                        soundEngine.playWrong()
                        wrongPicked = option
                        mistakes++
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
