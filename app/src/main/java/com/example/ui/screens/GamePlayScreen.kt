package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundEngine
import com.example.data.Catalog
import com.example.data.GameEngineType
import com.example.engine.LevelEngine
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.components.CelebrationConfettiOverlay
import com.example.ui.components.StarBadgeRow
import com.example.ui.games.ColoringWorldGameView
import com.example.ui.games.EmojiArtGameView
import com.example.ui.games.MagicDrawingGameView
import com.example.ui.games.MazeGameView
import com.example.ui.games.MemoryMatchGameView
import com.example.ui.games.PatternMakerGameView
import com.example.ui.games.QuizGameView
import com.example.ui.games.ShapeDesignerGameView
import com.example.ui.games.SmartSorterGameView
import com.example.ui.games.SpotDifferenceGameView
import com.example.ui.games.StoryReaderGameView
import com.example.ui.games.WordBuilderGameView
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.viewmodel.WonderUiState

private enum class PlayPhase { INTRO, PLAYING, WON }

@Composable
fun GamePlayScreen(
    uiState: WonderUiState,
    soundEngine: SoundEngine,
    onCompleteLevel: (gameId: String, level: Int, stars: Int, score: Int, isDaily: Boolean) -> Unit,
    onNextLevel: (String, Int) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val game = Catalog.gameById(uiState.selectedGameId)
    val levelNumber = uiState.selectedLevel
    val spec = remember(game.id, levelNumber, uiState.preferences.ageGroup) {
        LevelEngine.specFor(game.id, levelNumber, uiState.preferences.ageGroup)
    }

    var phase by remember(game.id, levelNumber) { mutableStateOf(PlayPhase.INTRO) }
    var restartToken by remember(game.id, levelNumber) { mutableIntStateOf(0) }
    var hintToken by remember(game.id, levelNumber) { mutableIntStateOf(0) }
    var hintsUsed by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(0) }
    var isPaused by remember(game.id, levelNumber) { mutableStateOf(false) }

    var liveScore by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(0) }
    var progressDone by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(0) }
    var progressTotal by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(spec.questionCount) }

    var wonStars by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(0) }
    var wonScore by remember(game.id, levelNumber, restartToken) { mutableIntStateOf(0) }

    fun finish(correct: Int, total: Int, mistakes: Int, score: Int) {
        val stars = LevelEngine.calculateStars(correct, total, mistakes)
        wonStars = stars
        wonScore = score
        liveScore = score
        phase = PlayPhase.WON
        onCompleteLevel(game.id, levelNumber, stars, score, uiState.isDailyChallengeRun)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Game HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SkyRoyal)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(game.title, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                    Text(
                        text = "${spec.stage.badgeEmoji} Lv.$levelNumber • ${spec.stage.label} • ⭐ $liveScore",
                        style = MaterialTheme.typography.labelSmall,
                        color = spec.stage.color,
                    )
                }
                if (phase == PlayPhase.PLAYING) {
                    if (game.engineType in setOf(GameEngineType.QUIZ_MCQ, GameEngineType.COUNTING, GameEngineType.WORD_BUILDER, GameEngineType.MISSING_LETTER, GameEngineType.MATH_RACE)) {
                        Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                            IconButton(
                                onClick = {
                                    if (hintsUsed < spec.maxHints) {
                                        hintsUsed++
                                        hintToken++
                                        soundEngine.playTap()
                                    }
                                },
                                modifier = Modifier.testTag("game_hint_button"),
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = "Show hint", tint = SunshineGold)
                            }
                        }
                    }
                    Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                        IconButton(onClick = { isPaused = true }, modifier = Modifier.testTag("game_pause_button")) {
                            Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.cd_pause), tint = SkyRoyal)
                        }
                    }
                    Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                        IconButton(
                            onClick = {
                                restartToken++
                                hintToken = 0
                                soundEngine.playTap()
                            },
                            modifier = Modifier.testTag("game_restart_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.cd_restart), tint = InkMuted)
                        }
                    }
                }
            }

            if (phase == PlayPhase.PLAYING) {
                LinearProgressIndicator(
                    progress = { (progressDone.toFloat() / progressTotal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape),
                    color = game.worldId.accent,
                    trackColor = Color.White,
                )
            }

            when (phase) {
                PlayPhase.INTRO -> {
                    Spacer(Modifier.height(12.dp))
                    CartoonCard(containerColor = CardWhite, borderColor = game.worldId.accent) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(game.worldId.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(game.emoji, fontSize = 52.sp)
                            }
                            Text(
                                text = "Level $levelNumber",
                                style = MaterialTheme.typography.displayLarge,
                                color = game.worldId.accent,
                            )
                            Text(
                                text = "${spec.stage.badgeEmoji} ${spec.stage.label} Stage • Age ${spec.ageGroup.shortLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkMuted,
                            )
                            Text(
                                text = game.howToPlay,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkDeep,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            Cartoon3DButton(
                                text = "Start Level!",
                                leadingEmoji = "🚀",
                                color = MintEmerald,
                                onClick = {
                                    soundEngine.playTap()
                                    phase = PlayPhase.PLAYING
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_level_button",
                            )
                        }
                    }
                }

                PlayPhase.PLAYING -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        val effectiveSpec = spec.copy(seed = spec.seed + restartToken * 0)
                        when (game.engineType) {
                            GameEngineType.QUIZ_MCQ, GameEngineType.COUNTING -> {
                                QuizGameView(
                                    spec = effectiveSpec,
                                    isRaceMode = false,
                                    isPaused = isPaused,
                                    hintRequestedToken = hintToken,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.MATH_RACE -> {
                                QuizGameView(
                                    spec = effectiveSpec,
                                    isRaceMode = true,
                                    isPaused = isPaused,
                                    hintRequestedToken = hintToken,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.WORD_BUILDER -> {
                                WordBuilderGameView(
                                    spec = effectiveSpec,
                                    isMissingLetterMode = false,
                                    hintRequestedToken = hintToken,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.MISSING_LETTER -> {
                                WordBuilderGameView(
                                    spec = effectiveSpec,
                                    isMissingLetterMode = true,
                                    hintRequestedToken = hintToken,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.STORY_READER -> {
                                StoryReaderGameView(
                                    spec = effectiveSpec,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.MEMORY_MATCH -> {
                                MemoryMatchGameView(
                                    spec = effectiveSpec,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.MAZE -> {
                                MazeGameView(
                                    spec = effectiveSpec,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.SMART_SORTER -> {
                                SmartSorterGameView(
                                    spec = effectiveSpec,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.SPOT_DIFFERENCE -> {
                                SpotDifferenceGameView(
                                    spec = effectiveSpec,
                                    soundEngine = soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.DRAWING_CANVAS -> {
                                MagicDrawingGameView(effectiveSpec, soundEngine, ::finish)
                            }
                            GameEngineType.COLORING_WORLD -> {
                                ColoringWorldGameView(effectiveSpec, soundEngine, ::finish)
                            }
                            GameEngineType.SHAPE_DESIGNER -> {
                                ShapeDesignerGameView(effectiveSpec, soundEngine, ::finish)
                            }
                            GameEngineType.PATTERN_MAKER -> {
                                PatternMakerGameView(
                                    effectiveSpec, soundEngine,
                                    onProgressChange = { d, t, s -> progressDone = d; progressTotal = t; liveScore = s },
                                    onComplete = ::finish,
                                )
                            }
                            GameEngineType.EMOJI_ART -> {
                                EmojiArtGameView(effectiveSpec, soundEngine, ::finish)
                            }
                        }
                    }
                }

                PlayPhase.WON -> {
                    Spacer(Modifier.height(10.dp))
                    CartoonCard(containerColor = CardWhite, borderColor = SunshineGold, rimDepth = 6.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("🎉", fontSize = 54.sp)
                            Text("Level $levelNumber Complete!", style = MaterialTheme.typography.headlineLarge, color = InkDeep, textAlign = TextAlign.Center)
                            StarBadgeRow(stars = wonStars, starSize = 40.dp)
                            Text("Score: $wonScore points", style = MaterialTheme.typography.titleLarge, color = SkyRoyal)
                            if (uiState.newlyUnlockedBadges.isNotEmpty()) {
                                val badgeNames = uiState.newlyUnlockedBadges.mapNotNull { id ->
                                    Catalog.achievements.firstOrNull { it.id == id }?.let { "${it.emoji} ${it.title}" }
                                }.joinToString(", ")
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .padding(10.dp),
                                ) {
                                    Text("New Badge: $badgeNames", style = MaterialTheme.typography.labelLarge, color = InkDeep, textAlign = TextAlign.Center)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            if (levelNumber < LevelEngine.TOTAL_LEVELS) {
                                Cartoon3DButton(
                                    text = "Next Level (${levelNumber + 1})",
                                    leadingEmoji = "➡️",
                                    color = MintEmerald,
                                    onClick = { onNextLevel(game.id, levelNumber + 1) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "won_next_level_button",
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Cartoon3DButton(
                                    text = "Replay",
                                    color = SunshineGold,
                                    contentColor = InkDeep,
                                    onClick = {
                                        restartToken++
                                        phase = PlayPhase.PLAYING
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                Cartoon3DButton(
                                    text = "Home",
                                    color = SkyRoyal,
                                    onClick = onHome,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (phase == PlayPhase.WON) {
            CelebrationConfettiOverlay()
        }

        if (isPaused) {
            AlertDialog(
                onDismissRequest = { isPaused = false },
                title = { Text("Game Paused ⏸️") },
                text = { Text("Take a little breather, explorer! Ready to continue Level $levelNumber?") },
                confirmButton = {
                    Cartoon3DButton("Resume", color = MintEmerald, onClick = { isPaused = false })
                },
                dismissButton = {
                    Cartoon3DButton("Exit", color = SkyRoyal, onClick = { isPaused = false; onBack() })
                },
            )
        }
    }
}
