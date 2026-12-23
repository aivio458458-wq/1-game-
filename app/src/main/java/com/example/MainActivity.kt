package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.ui.components.WonderSkyBackground
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorldsScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyRoyal
import com.example.ui.theme.WonderKidsTheme
import com.example.viewmodel.WonderViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WonderKidsTheme {
                WonderKidsApp()
            }
        }
    }
}

@Composable
fun WonderKidsApp(vm: WonderViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val dailyChallenge = vm.getDailyChallenge(uiState.preferences)
    val showBottomBar = uiState.screen in setOf(
        AppScreen.HOME,
        AppScreen.WORLDS,
        AppScreen.ACHIEVEMENTS,
        AppScreen.SETTINGS,
    )

    WonderSkyBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = CardWhite,
                        tonalElevation = 6.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyRoyal,
                            selectedTextColor = SkyRoyal,
                            indicatorColor = Color(0xFFDBEAFE),
                            unselectedIconColor = InkMuted,
                            unselectedTextColor = InkMuted,
                        )
                        NavigationBarItem(
                            selected = uiState.screen == AppScreen.HOME,
                            onClick = { vm.navigateTo(AppScreen.HOME, resetStack = true) },
                            icon = { Icon(if (uiState.screen == AppScreen.HOME) Icons.Rounded.Home else Icons.Outlined.Home, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_home)) },
                            colors = navColors,
                        )
                        NavigationBarItem(
                            selected = uiState.screen == AppScreen.WORLDS,
                            onClick = { vm.openWorld(null) },
                            icon = { Icon(if (uiState.screen == AppScreen.WORLDS) Icons.Rounded.Explore else Icons.Outlined.Explore, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_worlds)) },
                            colors = navColors,
                        )
                        NavigationBarItem(
                            selected = uiState.screen == AppScreen.ACHIEVEMENTS,
                            onClick = { vm.navigateTo(AppScreen.ACHIEVEMENTS) },
                            icon = { Icon(if (uiState.screen == AppScreen.ACHIEVEMENTS) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_awards)) },
                            colors = navColors,
                        )
                        NavigationBarItem(
                            selected = uiState.screen == AppScreen.SETTINGS,
                            onClick = { vm.navigateTo(AppScreen.SETTINGS) },
                            icon = { Icon(if (uiState.screen == AppScreen.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_settings)) },
                            colors = navColors,
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                contentAlignment = Alignment.TopCenter,
            ) {
                Crossfade(targetState = uiState.screen, label = "screenFade") { screen ->
                    when (screen) {
                        AppScreen.HOME -> HomeScreen(
                            uiState = uiState,
                            dailyChallenge = dailyChallenge,
                            onPlayGames = { vm.openWorld(null) },
                            onOpenWorld = { vm.openWorld(it) },
                            onOpenGame = { vm.openGame(it) },
                            onStartDaily = { vm.startDailyChallenge() },
                            onOpenAchievements = { vm.navigateTo(AppScreen.ACHIEVEMENTS) },
                            onOpenSettings = { vm.navigateTo(AppScreen.SETTINGS) },
                            onToggleSound = { vm.toggleSound() },
                            onSelectAgeGroup = { vm.setAgeGroup(it) },
                        )
                        AppScreen.WORLDS -> WorldsScreen(
                            uiState = uiState,
                            onSelectWorld = { vm.openWorld(it) },
                            onOpenGame = { vm.openGame(it) },
                            onToggleBookmark = { vm.toggleBookmark(it) },
                            onBack = { vm.navigateTo(AppScreen.HOME, resetStack = true) },
                        )
                        AppScreen.LEVEL_SELECT -> LevelSelectScreen(
                            uiState = uiState,
                            onStartLevel = { gId, lv -> vm.startLevel(gId, lv) },
                            onToggleBookmark = { vm.toggleBookmark(it) },
                            onBack = { vm.navigateBack() },
                        )
                        AppScreen.GAME_PLAY -> GamePlayScreen(
                            uiState = uiState,
                            soundEngine = vm.soundEngine,
                            onCompleteLevel = { gId, lv, stars, score, daily ->
                                vm.completeLevel(gId, lv, stars, score, daily)
                            },
                            onNextLevel = { gId, nextLv -> vm.startLevel(gId, nextLv) },
                            onBack = { vm.navigateBack() },
                            onHome = { vm.navigateTo(AppScreen.HOME, resetStack = true) },
                        )
                        AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                            uiState = uiState,
                            onOpenGame = { vm.openGame(it) },
                            onBack = { vm.navigateTo(AppScreen.HOME, resetStack = true) },
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onSetAgeGroup = { vm.setAgeGroup(it) },
                            onSetSound = { vm.setSoundEnabled(it) },
                            onSetMusic = { vm.setMusicEnabled(it) },
                            onSetPlayerName = { vm.setPlayerName(it) },
                            onSetScreenTime = { vm.setScreenTimeReminder(it) },
                            onResetAll = { vm.resetAllData() },
                            onBack = { vm.navigateTo(AppScreen.HOME, resetStack = true) },
                        )
                    }
                }
            }
        }
    }
}
