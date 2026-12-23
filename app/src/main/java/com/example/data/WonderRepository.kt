package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class WonderRepository(
    private val dao: WonderDao,
    val preferences: PreferencesStore,
) {
    val allProgress: Flow<List<LevelProgressEntity>> = dao.observeAllProgress()
    val achievements: Flow<Set<String>> = dao.observeAchievements().map { list -> list.map { it.achievementId }.toSet() }
    val bookmarks: Flow<Set<String>> = dao.observeBookmarks().map { list -> list.map { it.gameId }.toSet() }
    val prefsState: StateFlow<PlayerPreferences> = preferences.state

    suspend fun saveLevelResult(gameId: String, levelNumber: Int, stars: Int, score: Int) {
        val existing = dao.getLevelProgress(gameId, levelNumber)
        val bestStars = maxOf(existing?.bestStars ?: 0, stars.coerceIn(1, 3))
        val bestScore = maxOf(existing?.bestScore ?: 0, score.coerceAtLeast(0))
        dao.upsertProgress(
            LevelProgressEntity(
                gameId = gameId,
                levelNumber = levelNumber,
                bestStars = bestStars,
                bestScore = bestScore,
            )
        )
    }

    suspend fun unlockAchievement(id: String) {
        dao.unlockAchievement(AchievementEntity(achievementId = id))
    }

    suspend fun toggleBookmark(gameId: String, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) {
            dao.removeBookmark(gameId)
        } else {
            dao.addBookmark(BookmarkEntity(gameId = gameId))
        }
    }

    suspend fun resetAllData() {
        dao.clearProgress()
        dao.clearAchievements()
        dao.clearBookmarks()
        preferences.resetAll()
    }
}
