package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgeGroup
import com.example.data.Catalog
import com.example.data.GameDefinition
import com.example.data.WorldId
import com.example.ui.components.Cartoon3DButton
import com.example.ui.components.CartoonCard
import com.example.ui.components.LevelProgressRibbon
import com.example.ui.components.OfflineReadyChip
import com.example.ui.components.StatPill
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GrapePop
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.Tangerine
import com.example.viewmodel.DailyChallengeInfo
import com.example.viewmodel.WonderUiState

@Composable
fun HomeScreen(
    uiState: WonderUiState,
    dailyChallenge: DailyChallengeInfo,
    onPlayGames: () -> Unit,
    onOpenWorld: (WorldId) -> Unit,
    onOpenGame: (String) -> Unit,
    onStartDaily: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    val floatTransition = rememberInfiniteTransition(label = "mascotFloat")
    val heroOffsetY by floatTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mascotY",
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 520.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "WonderKids AI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SkyRoyal,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                        )
                        OfflineReadyChip()
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CardWhite,
                        shadowElevation = 2.dp,
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("home_sound_toggle"),
                        ) {
                            Icon(
                                imageVector = if (uiState.preferences.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = stringResource(if (uiState.preferences.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off),
                                tint = if (uiState.preferences.soundEnabled) MintEmerald else InkMuted,
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = CardWhite,
                        shadowElevation = 2.dp,
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.nav_settings),
                                tint = SkyRoyal,
                            )
                        }
                    }
                }
            }
        }

        // Hero Mascot Banner
        item {
            CartoonCard(
                cornerRadius = 28.dp,
                borderColor = Color.White,
                containerColor = SkyRoyal,
                rimDepth = 6.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mascot_1798005049353),
                        contentDescription = stringResource(R.string.cd_mascot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .offset(y = heroOffsetY.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC0F172A))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "Hi, ${uiState.preferences.playerName}! 👋",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "48 games • 1,000 open levels each!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }

        // Player Level & Star Progress Card
        item {
            CartoonCard(containerColor = CardWhite, borderColor = Color(0xFFBFDBFE)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatPill("⭐", "${uiState.totalStars} Stars", SunshineGold)
                        StatPill("🏅", "Lv. ${uiState.playerLevel}", GrapePop)
                        StatPill("🔥", "${uiState.preferences.dailyStreak} Streak", Tangerine)
                    }
                    Spacer(Modifier.height(12.dp))
                    LevelProgressRibbon(
                        playerLevel = uiState.playerLevel,
                        starsToNext = uiState.starsToNextLevel,
                        totalStars = uiState.totalStars,
                    )
                    Spacer(Modifier.height(12.dp))
                    // Quick Age Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Age:", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                        AgeGroup.entries.forEach { age ->
                            val selected = age == uiState.preferences.ageGroup
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) SkyRoyal else Color(0xFFF1F5F9))
                                    .border(
                                        1.5.dp,
                                        if (selected) SkyRoyal else Color(0xFFCBD5E1),
                                        RoundedCornerShape(50),
                                    )
                                    .clickable { onSelectAgeGroup(age) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = age.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else InkDeep,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary CTA Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Cartoon3DButton(
                    text = "Play Games",
                    leadingEmoji = "🚀",
                    color = MintEmerald,
                    onClick = onPlayGames,
                    modifier = Modifier.weight(1.2f),
                    testTag = "home_play_games_button",
                )
                Cartoon3DButton(
                    text = "Awards",
                    leadingEmoji = "🏆",
                    color = SunshineGold,
                    contentColor = InkDeep,
                    onClick = onOpenAchievements,
                    modifier = Modifier.weight(0.9f),
                    testTag = "home_achievements_button",
                )
            }
        }

        // Daily Challenge Banner
        item {
            CartoonCard(
                containerColor = if (dailyChallenge.isCompletedToday) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                borderColor = if (dailyChallenge.isCompletedToday) MintEmerald.copy(alpha = 0.5f) else SunshineGold,
                onClick = onStartDaily,
                testTag = "home_daily_challenge_card",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                        Text(if (dailyChallenge.isCompletedToday) "✅" else dailyChallenge.game.emoji, fontSize = 28.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (dailyChallenge.isCompletedToday) MintEmerald else Tangerine,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (dailyChallenge.isCompletedToday) "Daily Complete! Replay?" else "Daily Challenge",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDeep,
                            )
                        }
                        Text(
                            text = "${dailyChallenge.game.title} • Level ${dailyChallenge.levelNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (dailyChallenge.isCompletedToday) MintEmerald else Tangerine)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = if (dailyChallenge.isCompletedToday) "Play" else "Go!",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Featured Games Horizontal Carousel
        item {
            SectionHeader(title = "Featured Games", actionLabel = "See All", onAction = onPlayGames)
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                items(Catalog.featuredGames(), key = { it.id }) { game ->
                    FeaturedGameCard(
                        game = game,
                        completedCount = uiState.progressMap.keys.count { it.first == game.id },
                        onClick = { onOpenGame(game.id) },
                    )
                }
            }
        }

        // Learning Worlds Grid (2 columns via chunked rows inside LazyColumn)
        item {
            SectionHeader(title = "Learning Worlds", actionLabel = "Explore", onAction = onPlayGames)
        }
        items(Catalog.worlds.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { world ->
                    val worldGames = Catalog.gamesForWorld(world)
                    val stars = uiState.progressMap.entries
                        .filter { (key, _) -> worldGames.any { it.id == key.first } }
                        .sumOf { it.value.bestStars }
                    WorldPreviewCard(
                        world = world,
                        gameCount = worldGames.size,
                        starsEarned = stars,
                        onClick = { onOpenWorld(world) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium, color = InkDeep)
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = SkyRoyal,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun FeaturedGameCard(
    game: GameDefinition,
    completedCount: Int,
    onClick: () -> Unit,
) {
    CartoonCard(
        modifier = Modifier.width(168.dp),
        containerColor = CardWhite,
        borderColor = game.worldId.accent.copy(alpha = 0.4f),
        onClick = onClick,
        testTag = "featured_game_${game.id}",
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(game.worldId.accent, game.worldId.secondary))
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(game.emoji, fontSize = 38.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (completedCount > 0) "$completedCount / 1000 done" else "1,000 open levels",
                style = MaterialTheme.typography.labelSmall,
                color = game.worldId.accent,
            )
        }
    }
}

@Composable
private fun WorldPreviewCard(
    world: WorldId,
    gameCount: Int,
    starsEarned: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CartoonCard(
        modifier = modifier,
        containerColor = world.accent,
        borderColor = Color.White,
        onClick = onClick,
        testTag = "world_card_${world.id}",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(world.secondary.copy(alpha = 0.35f), world.accent)))
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(world.emoji, fontSize = 24.sp)
                }
                if (starsEarned > 0) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunshineGold, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("$starsEarned", style = MaterialTheme.typography.labelSmall, color = InkDeep)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = world.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$gameCount games • ${gameCount * 1000} levels",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
            )
        }
    }
}
