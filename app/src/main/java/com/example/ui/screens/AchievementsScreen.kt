package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Catalog
import com.example.ui.components.CartoonCard
import com.example.ui.components.LevelProgressRibbon
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineLight
import com.example.viewmodel.WonderUiState

@Composable
fun AchievementsScreen(
    uiState: WonderUiState,
    onOpenGame: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val savedGames = Catalog.games.filter { uiState.bookmarkedGameIds.contains(it.id) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 560.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("awards_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SkyRoyal)
                    }
                }
                Column {
                    Text("My Achievements", style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                    Text(
                        "${uiState.unlockedAchievements.size} of ${Catalog.achievements.size} trophies unlocked",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                }
            }
        }

        // Trophy Summary Card
        item {
            CartoonCard(containerColor = SunshineLight, borderColor = SunshineGold) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("🏆 ${uiState.totalStars} Stars Earned", style = MaterialTheme.typography.headlineMedium, color = InkDeep)
                            Text("${uiState.completedLevelsCount} levels completed offline", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                        }
                        Text("👑", fontSize = 42.sp)
                    }
                    LevelProgressRibbon(
                        playerLevel = uiState.playerLevel,
                        starsToNext = uiState.starsToNextLevel,
                        totalStars = uiState.totalStars,
                    )
                }
            }
        }

        // Badges Grid (2 columns)
        item {
            Text("Trophy Badges", style = MaterialTheme.typography.titleLarge, color = InkDeep)
        }
        items(Catalog.achievements.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { badge ->
                    val unlocked = uiState.unlockedAchievements.contains(badge.id)
                    CartoonCard(
                        modifier = Modifier.weight(1f).alpha(if (unlocked) 1f else 0.62f),
                        containerColor = if (unlocked) CardWhite else Color(0xFFF1F5F9),
                        borderColor = if (unlocked) SunshineGold else Color(0xFFCBD5E1),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) SunshineLight else Color(0xFFE2E8F0)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (unlocked) badge.emoji else "🔒", fontSize = 26.sp)
                            }
                            Text(badge.title, style = MaterialTheme.typography.titleSmall, color = InkDeep)
                            Text(
                                badge.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                            )
                            Text(
                                text = if (unlocked) "Unlocked!" else "Keep playing",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) MintEmerald else SkyRoyal,
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // World Learning Progress
        item {
            Spacer(Modifier.height(6.dp))
            Text("World Progress", style = MaterialTheme.typography.titleLarge, color = InkDeep)
        }
        items(Catalog.worlds, key = { it.id }) { world ->
            val worldGames = Catalog.gamesForWorld(world)
            val entries = uiState.progressMap.entries.filter { (key, _) -> worldGames.any { it.id == key.first } }
            val completed = entries.size
            val stars = entries.sumOf { it.value.bestStars }
            val pct = (completed.toFloat() / 20f).coerceIn(0f, 1f)
            CartoonCard(containerColor = CardWhite, borderColor = world.accent.copy(alpha = 0.35f)) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${world.emoji} ${world.title}", style = MaterialTheme.typography.titleMedium, color = InkDeep)
                        Text("⭐ $stars • $completed lv", style = MaterialTheme.typography.labelMedium, color = world.accent)
                    }
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),
                        color = world.accent,
                        trackColor = Color(0xFFE2E8F0),
                    )
                }
            }
        }

        // Saved Favorites / Bookmarks
        if (savedGames.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text("Favorite Games", style = MaterialTheme.typography.titleLarge, color = InkDeep)
            }
            items(savedGames, key = { "fav_${it.id}" }) { game ->
                CartoonCard(onClick = { onOpenGame(game.id) }, borderColor = game.worldId.accent.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(game.emoji, fontSize = 28.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.title, style = MaterialTheme.typography.titleMedium, color = InkDeep)
                            Text(game.worldId.title, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(game.worldId.accent)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text("Play", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
