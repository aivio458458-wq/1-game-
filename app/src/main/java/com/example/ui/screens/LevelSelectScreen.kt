package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Catalog
import com.example.data.DifficultyStage
import com.example.engine.LevelEngine
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.components.StarBadgeRow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.viewmodel.WonderUiState

/**
 * Displays ALL 1000 unlocked levels across 5 difficulty stages using a virtualized
 * LazyVerticalGrid so scrolling stays instant with near-zero memory usage.
 */
@Composable
fun LevelSelectScreen(
    uiState: WonderUiState,
    onStartLevel: (String, Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val game = Catalog.gameById(uiState.selectedGameId)
    var selectedStage by remember { mutableStateOf(DifficultyStage.BEGINNER) }
    var jumpInput by remember { mutableStateOf("") }
    val isSaved = uiState.bookmarkedGameIds.contains(game.id)

    val stageRange = remember(selectedStage) {
        LevelEngine.levelsInStage(selectedStage).toList()
    }
    val gameStars = remember(uiState.progressMap, game.id) {
        uiState.progressMap.entries.filter { it.key.first == game.id }.sumOf { it.value.bestStars }
    }
    val nextUnplayed = remember(uiState.progressMap, game.id) {
        (1..LevelEngine.TOTAL_LEVELS).firstOrNull { !uiState.progressMap.containsKey(game.id to it) } ?: 1
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("levels_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SkyRoyal)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(game.title, style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                Text(
                    "${game.worldId.title} • Age ${uiState.preferences.ageGroup.shortLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = game.worldId.accent,
                )
            }
            Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                IconButton(onClick = { onToggleBookmark(game.id) }) {
                    Icon(
                        if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isSaved) SunshineGold else InkMuted,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Game Intro Banner
        CartoonCard(containerColor = game.worldId.accent, borderColor = Color.White) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(game.worldId.accent, game.worldId.secondary)))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(game.emoji, fontSize = 30.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.howToPlay,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "⭐ $gameStars earned  •  All 1,000 levels open!",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.94f),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Quick Play + Jump to any level 1..1000
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Cartoon3DButton(
                text = "Play Lv. $nextUnplayed",
                leadingEmoji = "▶️",
                color = MintEmerald,
                onClick = { onStartLevel(game.id, nextUnplayed) },
                modifier = Modifier.weight(1f),
                testTag = "play_next_level_button",
            )
            OutlinedTextField(
                value = jumpInput,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) jumpInput = it },
                label = { Text("Go #") },
                placeholder = { Text("1-1000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .width(96.dp)
                    .testTag("jump_level_input"),
                shape = RoundedCornerShape(16.dp),
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SkyRoyal,
                shadowElevation = 2.dp,
            ) {
                IconButton(
                    onClick = {
                        val n = jumpInput.toIntOrNull()?.coerceIn(1, 1000) ?: return@IconButton
                        selectedStage = DifficultyStage.forLevel(n)
                        onStartLevel(game.id, n)
                    },
                    modifier = Modifier.testTag("jump_level_go_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Jump to level", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // 5 Stage Tabs (All 1000 Levels Unlocked)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DifficultyStage.entries.forEach { stage ->
                val selected = stage == selectedStage
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) stage.color else CardWhite)
                        .border(2.dp, if (selected) Color.White else stage.color.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { selectedStage = stage }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                        .testTag("stage_tab_${stage.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${stage.badgeEmoji} ${stage.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else InkDeep,
                    )
                    Text(
                        text = "${stage.minLevel}–${stage.maxLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White.copy(alpha = 0.9f) else InkMuted,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Virtualized 4-column grid of the 200 levels in this stage
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 68.dp),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            items(stageRange, key = { it }) { levelNumber ->
                val record = uiState.progressMap[game.id to levelNumber]
                val completed = record != null
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (completed) selectedStage.color.copy(alpha = 0.16f) else CardWhite
                        )
                        .border(
                            width = 2.dp,
                            color = if (completed) selectedStage.color else Color(0xFFDCE8F8),
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onStartLevel(game.id, levelNumber) }
                        .testTag("level_tile_$levelNumber"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$levelNumber",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (completed) selectedStage.color else InkDeep,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (record != null) {
                            StarBadgeRow(stars = record.bestStars, starSize = 13.dp)
                        } else {
                            Text("Open", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                }
            }
        }
    }
}
