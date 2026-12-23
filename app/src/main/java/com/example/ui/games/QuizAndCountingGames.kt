package com.example.ui.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.engine.LevelSpec
import com.example.engine.QuestionGenerator
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineLight
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizGameView(
    spec: LevelSpec,
    isRaceMode: Boolean,
    isPaused: Boolean,
    hintRequestedToken: Int,
    soundEngine: SoundEngine,
    onProgressChange: (Int, Int, Int) -> Unit,
    onComplete: (correct: Int, total: Int, mistakes: Int, score: Int) -> Unit,
) {
    val questions = remember(spec.seed) { QuestionGenerator.generateQuizQuestions(spec) }
    var currentIndex by remember(spec.seed) { mutableIntStateOf(0) }
    var score by remember(spec.seed) { mutableIntStateOf(0) }
    var mistakes by remember(spec.seed) { mutableIntStateOf(0) }
    var selectedOption by remember(spec.seed, currentIndex) { mutableStateOf<String?>(null) }
    var feedbackCorrect by remember(spec.seed, currentIndex) { mutableStateOf<Boolean?>(null) }
    var showHint by remember(spec.seed, currentIndex) { mutableStateOf(false) }
    var raceSecondsLeft by remember(spec.seed) { mutableIntStateOf(spec.speedBonusSeconds) }

    LaunchedEffect(hintRequestedToken) {
        if (hintRequestedToken > 0) showHint = true
    }

    LaunchedEffect(spec.seed, isRaceMode, isPaused) {
        if (!isRaceMode || isPaused) return@LaunchedEffect
        while (raceSecondsLeft > 0 && currentIndex < questions.size) {
            delay(1000L)
            raceSecondsLeft--
        }
    }

    val current = questions.getOrNull(currentIndex) ?: return

    LaunchedEffect(feedbackCorrect, currentIndex) {
        if (feedbackCorrect == true) {
            delay(650L)
            val next = currentIndex + 1
            if (next >= questions.size) {
                val timeBonus = if (isRaceMode) raceSecondsLeft * 10 else 0
                onComplete(questions.size, questions.size, mistakes, score + timeBonus)
            } else {
                currentIndex = next
                onProgressChange(next, questions.size, score)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isRaceMode) {
            CartoonCard(containerColor = Color(0xFFFEF3C7), borderColor = SunshineGold) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("🚀 Rocket Race", style = MaterialTheme.typography.titleSmall, color = InkDeep)
                        Text("⏱️ ${raceSecondsLeft}s bonus", style = MaterialTheme.typography.labelLarge, color = BerryCoral)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (currentIndex.toFloat() / questions.size.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = MintEmerald,
                        trackColor = Color.White,
                    )
                }
            }
        }

        // Question Display Card
        CartoonCard(containerColor = CardWhite, borderColor = Color(0xFFBFDBFE)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyRoyal,
                )
                Spacer(Modifier.height(10.dp))

                if (current.countVisualEmoji != null && current.countVisualTotal > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFF0F9FF))
                            .border(2.dp, Color(0xFFBAE6FD), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            repeat(current.countVisualTotal) {
                                Text(current.countVisualEmoji, fontSize = 30.sp)
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(SunshineLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(current.visualEmoji, fontSize = 44.sp)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = current.prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDeep,
                    textAlign = TextAlign.Center,
                )

                AnimatedVisibility(visible = showHint) {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SunshineLight)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "💡 Hint: ${current.hint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDeep,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Answer Options Grid
        val optionPalette = listOf(SkyRoyal, Color(0xFF8B5CF6), Color(0xFFF97316), Color(0xFF06B6D4))
        current.options.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEachIndexed { colIdx, option ->
                    val colorIdx = rowIdx * 2 + colIdx
                    val isPicked = selectedOption == option
                    val isRight = option == current.correctAnswer
                    val btnColor = when {
                        feedbackCorrect == true && isRight -> MintEmerald
                        isPicked && feedbackCorrect == false -> BerryCoral
                        else -> optionPalette[colorIdx % optionPalette.size]
                    }
                    Cartoon3DButton(
                        text = option,
                        color = btnColor,
                        onClick = {
                            if (feedbackCorrect == true || isPaused) return@Cartoon3DButton
                            selectedOption = option
                            if (isRight) {
                                soundEngine.playCorrect()
                                feedbackCorrect = true
                                score += spec.targetScorePerItem
                                onProgressChange(currentIndex + 1, questions.size, score)
                            } else {
                                soundEngine.playWrong()
                                feedbackCorrect = false
                                mistakes++
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "quiz_option_$colorIdx",
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        if (feedbackCorrect == false) {
            Text(
                text = "Almost! Try another answer or tap Hint 💡",
                style = MaterialTheme.typography.titleSmall,
                color = BerryCoral,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (feedbackCorrect == true) {
            Text(
                text = "Awesome! +${spec.targetScorePerItem} pts ⭐",
                style = MaterialTheme.typography.titleSmall,
                color = MintEmerald,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                text = "Tap the best answer to climb forward!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
