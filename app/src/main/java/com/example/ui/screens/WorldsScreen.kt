package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Catalog
import com.example.data.WorldId
import com.example.ui.components.CartoonCard
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.viewmodel.WonderUiState

@Composable
fun WorldsScreen(
    uiState: WonderUiState,
    onSelectWorld: (WorldId?) -> Unit,
    onOpenGame: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val activeWorld = uiState.selectedWorld
    val filteredGames = if (activeWorld == null) Catalog.games else Catalog.gamesForWorld(activeWorld)
    val bannerRes = when (activeWorld) {
        WorldId.WORLD_EXPLORER, WorldId.SCIENCE_LAB -> R.drawable.img_world_explorer_1798005052130
        WorldId.CREATIVE_STUDIO, WorldId.STORY_WORLD -> R.drawable.img_world_creative_1798005049370
        else -> R.drawable.img_world_learning_1798005049227
    }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("worlds_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SkyRoyal)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeWorld?.title ?: "All 8 Game Worlds",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkDeep,
                    )
                    Text(
                        text = activeWorld?.subtitle ?: "48 games • 1,000 playable levels each",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                }
            }
        }

        // World Banner Artwork
        item {
            CartoonCard(cornerRadius = 24.dp, borderColor = Color.White) {
                Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                    Image(
                        painter = painterResource(id = bannerRes),
                        contentDescription = stringResource(R.string.cd_world_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        (activeWorld?.accent ?: SkyRoyal).copy(alpha = 0.85f),
                                        Color.Transparent,
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                    ) {
                        Text(activeWorld?.emoji ?: "🌈", fontSize = 32.sp)
                        Text(
                            text = "${filteredGames.size} Playable Games",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = "Every level 1–1000 is unlocked!",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // World Filter Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WorldFilterChip(
                    label = "All",
                    emoji = "✨",
                    selected = activeWorld == null,
                    accent = SkyRoyal,
                    onClick = { onSelectWorld(null) },
                )
                Catalog.worlds.forEach { w ->
                    WorldFilterChip(
                        label = w.title.substringBefore(" "),
                        emoji = w.emoji,
                        selected = activeWorld == w,
                        accent = w.accent,
                        onClick = { onSelectWorld(w) },
                    )
                }
            }
        }

        items(filteredGames, key = { it.id }) { game ->
            val gameProgress = uiState.progressMap.entries.filter { it.key.first == game.id }
            val completed = gameProgress.size
            val stars = gameProgress.sumOf { it.value.bestStars }
            val isSaved = uiState.bookmarkedGameIds.contains(game.id)
            CartoonCard(
                containerColor = CardWhite,
                borderColor = game.worldId.accent.copy(alpha = 0.35f),
                onClick = { onOpenGame(game.id) },
                testTag = "game_card_${game.id}",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(listOf(game.worldId.accent, game.worldId.secondary))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(game.emoji, fontSize = 28.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = game.shortDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "⭐ $stars  •  $completed/1000 levels",
                            style = MaterialTheme.typography.labelSmall,
                            color = game.worldId.accent,
                        )
                    }
                    IconButton(
                        onClick = { onToggleBookmark(game.id) },
                        modifier = Modifier.testTag("bookmark_${game.id}"),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark),
                            tint = if (isSaved) SunshineGold else InkMuted,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = game.worldId.accent,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun WorldFilterChip(
    label: String,
    emoji: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent else CardWhite)
            .border(2.dp, if (selected) Color.White else accent.copy(alpha = 0.35f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(emoji, fontSize = 14.sp)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else InkDeep,
        )
    }
}
