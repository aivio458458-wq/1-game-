package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.AgeGroup
import com.example.data.AppScreen
import com.example.data.Catalog
import com.example.data.GameDefinition
import com.example.data.LevelProgressEntity
import com.example.data.PlayerPreferences
import com.example.data.PreferencesStore
import com.example.data.WonderDatabase
import com.example.data.WonderRepository
import com.example.data.WorldId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DailyChallengeInfo(
    val dateIso: String,
    val game: GameDefinition,
    val levelNumber: Int,
    val isCompletedToday: Boolean,
)

data class WonderUiState(
    val screen: AppScreen = AppScreen.HOME,
    val selectedWorld: WorldId? = null,
    val selectedGameId: String = Catalog.games.first().id,
    val selectedLevel: Int = 1,
    val isDailyChallengeRun: Boolean = false,
    val preferences: PlayerPreferences = PlayerPreferences(),
    val progressMap: Map<Pair<String, Int>, LevelProgressEntity> = emptyMap(),
    val totalStars: Int = 0,
    val completedLevelsCount: Int = 0,
    val playerLevel: Int = 1,
    val starsToNextLevel: Int = 10,
    val unlockedAchievements: Set<String> = emptySet(),
    val bookmarkedGameIds: Set<String> = emptySet(),
    val newlyUnlockedBadges: List<String> = emptyList(),
)

class WonderViewModel(application: Application) : AndroidViewModel(application) {
    private val db = WonderDatabase.getInstance(application)
    private val prefsStore = PreferencesStore(application)
    private val repository = WonderRepository(db.wonderDao(), prefsStore)
    val soundEngine = SoundEngine()

    private val _screen = MutableStateFlow(AppScreen.HOME)
    private val _selectedWorld = MutableStateFlow<WorldId?>(null)
    private val _selectedGameId = MutableStateFlow(Catalog.games.first().id)
    private val _selectedLevel = MutableStateFlow(1)
    private val _isDailyRun = MutableStateFlow(false)
    private val _newlyUnlocked = MutableStateFlow<List<String>>(emptyList())

    private val backStack = mutableListOf<AppScreen>()

    val uiState: StateFlow<WonderUiState> = combine(
        _screen,
        _selectedWorld,
        _selectedGameId,
        _selectedLevel,
        repository.prefsState,
        repository.allProgress,
        repository.achievements,
        repository.bookmarks,
        _isDailyRun,
        _newlyUnlocked,
    ) { arr ->
        val screen = arr[0] as AppScreen
        val world = arr[1] as WorldId?
        val gameId = arr[2] as String
        val level = arr[3] as Int
        val prefs = arr[4] as PlayerPreferences
        @Suppress("UNCHECKED_CAST")
        val progressList = arr[5] as List<LevelProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val achievements = arr[6] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = arr[7] as Set<String>
        val isDaily = arr[8] as Boolean
        @Suppress("UNCHECKED_CAST")
        val newlyUnlocked = arr[9] as List<String>

        soundEngine.soundEnabled = prefs.soundEnabled
        soundEngine.musicEnabled = prefs.musicEnabled

        val totalStars = progressList.sumOf { it.bestStars }
        val playerLevel = 1 + (totalStars / 10)
        val progressInLevel = totalStars % 10
        WonderUiState(
            screen = screen,
            selectedWorld = world,
            selectedGameId = gameId,
            selectedLevel = level,
            isDailyChallengeRun = isDaily,
            preferences = prefs,
            progressMap = progressList.associateBy { it.gameId to it.levelNumber },
            totalStars = totalStars,
            completedLevelsCount = progressList.size,
            playerLevel = playerLevel,
            starsToNextLevel = 10 - progressInLevel,
            unlockedAchievements = achievements,
            bookmarkedGameIds = bookmarks,
            newlyUnlockedBadges = newlyUnlocked,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WonderUiState(),
    )

    fun getDailyChallenge(prefs: PlayerPreferences): DailyChallengeInfo {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val hash = today.hashCode().let { if (it < 0) -it else it }
        val pickPool = Catalog.games.filter { it.worldId != WorldId.CREATIVE_STUDIO }
        val game = pickPool[hash % pickPool.size]
        val level = 1 + (hash % 250)
        return DailyChallengeInfo(
            dateIso = today,
            game = game,
            levelNumber = level,
            isCompletedToday = prefs.dailyChallengeCompletedDate == today,
        )
    }

    fun navigateTo(screen: AppScreen, resetStack: Boolean = false) {
        soundEngine.playTap()
        if (resetStack) {
            backStack.clear()
        } else if (_screen.value != screen) {
            backStack.add(_screen.value)
        }
        _screen.value = screen
    }

    fun navigateBack() {
        soundEngine.playTap()
        if (backStack.isNotEmpty()) {
            _screen.value = backStack.removeAt(backStack.lastIndex)
        } else {
            _screen.value = AppScreen.HOME
        }
    }

    fun openWorld(worldId: WorldId?) {
        _selectedWorld.value = worldId
        navigateTo(AppScreen.WORLDS)
    }

    fun openGame(gameId: String) {
        _selectedGameId.value = gameId
        _isDailyRun.value = false
        navigateTo(AppScreen.LEVEL_SELECT)
    }

    fun startLevel(gameId: String, levelNumber: Int, isDaily: Boolean = false) {
        _selectedGameId.value = gameId
        _selectedLevel.value = levelNumber.coerceIn(1, 1000)
        _isDailyRun.value = isDaily
        _newlyUnlocked.value = emptyList()
        navigateTo(AppScreen.GAME_PLAY)
    }

    fun startDailyChallenge() {
        val info = getDailyChallenge(uiState.value.preferences)
        startLevel(info.game.id, info.levelNumber, isDaily = true)
    }

    fun completeLevel(gameId: String, levelNumber: Int, stars: Int, score: Int, isDaily: Boolean) {
        soundEngine.playVictory()
        viewModelScope.launch {
            repository.saveLevelResult(gameId, levelNumber, stars, score)
            if (isDaily) {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                repository.preferences.markDailyCompleted(today)
            }
            evaluateAchievements(gameId, levelNumber)
        }
    }

    private suspend fun evaluateAchievements(justClearedGameId: String, levelNumber: Int) {
        val state = uiState.value
        val existing = state.unlockedAchievements
        val newly = mutableListOf<String>()
        suspend fun grant(id: String) {
            if (!existing.contains(id)) {
                repository.unlockAchievement(id)
                newly.add(id)
            }
        }
        val game = Catalog.gameById(justClearedGameId)
        grant("first_win")
        val nextCount = state.completedLevelsCount + if (state.progressMap.containsKey(justClearedGameId to levelNumber)) 0 else 1
        if (nextCount >= 5) grant("five_levels")
        if (nextCount >= 15) grant("fifteen_levels")
        if (state.totalStars >= 47) grant("fifty_stars")
        val threeStarCount = state.progressMap.values.count { it.bestStars == 3 }
        if (threeStarCount >= 2) grant("three_star_ace")

        when (game.worldId) {
            WorldId.ABC_KINGDOM -> grant("abc_hero")
            WorldId.MATH_MAGIC -> grant("math_whiz")
            WorldId.SCIENCE_LAB -> grant("science_star")
            WorldId.WORLD_EXPLORER -> grant("globe_trotter")
            WorldId.CREATIVE_STUDIO -> grant("creative_soul")
            WorldId.STORY_WORLD -> grant("bookworm")
            else -> Unit
        }
        if (levelNumber >= 801) grant("master_tier")
        _newlyUnlocked.value = newly
    }

    fun toggleBookmark(gameId: String) {
        soundEngine.playTap()
        viewModelScope.launch {
            val isSaved = uiState.value.bookmarkedGameIds.contains(gameId)
            repository.toggleBookmark(gameId, isSaved)
        }
    }

    fun setAgeGroup(ageGroup: AgeGroup) {
        soundEngine.playTap()
        repository.preferences.setAgeGroup(ageGroup)
    }

    fun toggleSound() {
        val next = !uiState.value.preferences.soundEnabled
        repository.preferences.setSoundEnabled(next)
        soundEngine.soundEnabled = next
        if (next) soundEngine.playCorrect()
    }

    fun setSoundEnabled(enabled: Boolean) {
        repository.preferences.setSoundEnabled(enabled)
        soundEngine.soundEnabled = enabled
        if (enabled) soundEngine.playTap()
    }

    fun setMusicEnabled(enabled: Boolean) {
        repository.preferences.setMusicEnabled(enabled)
        soundEngine.musicEnabled = enabled
    }

    fun setPlayerName(name: String) {
        repository.preferences.setPlayerName(name)
    }

    fun setScreenTimeReminder(minutes: Int) {
        repository.preferences.setScreenTimeReminder(minutes)
    }

    fun resetAllData() {
        soundEngine.playTap()
        viewModelScope.launch {
            repository.resetAllData()
        }
    }

    fun dismissNewBadges() {
        _newlyUnlocked.value = emptyList()
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
