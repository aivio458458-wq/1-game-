package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Entity(tableName = "level_progress", primaryKeys = ["gameId", "levelNumber"])
data class LevelProgressEntity(
    val gameId: String,
    val levelNumber: Int,
    val bestStars: Int,
    val bestScore: Int,
    val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val gameId: String,
    val savedAt: Long = System.currentTimeMillis(),
)

@Dao
interface WonderDao {
    @Query("SELECT * FROM level_progress")
    fun observeAllProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE gameId = :gameId")
    fun observeGameProgress(gameId: String): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE gameId = :gameId AND levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevelProgress(gameId: String, levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: LevelProgressEntity)

    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(entity: AchievementEntity)

    @Query("SELECT * FROM bookmarks")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE gameId = :gameId")
    suspend fun removeBookmark(gameId: String)

    @Query("DELETE FROM level_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()
}

@Database(
    entities = [LevelProgressEntity::class, AchievementEntity::class, BookmarkEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class WonderDatabase : RoomDatabase() {
    abstract fun wonderDao(): WonderDao

    companion object {
        @Volatile
        private var INSTANCE: WonderDatabase? = null

        fun getInstance(context: Context): WonderDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WonderDatabase::class.java,
                    "wonderkids_offline.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("wonderkids_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<PlayerPreferences> = _state.asStateFlow()

    private fun load(): PlayerPreferences = PlayerPreferences(
        playerName = prefs.getString("player_name", "Explorer") ?: "Explorer",
        ageGroup = AgeGroup.fromId(prefs.getString("age_group", AgeGroup.AGE_7_8.id) ?: AgeGroup.AGE_7_8.id),
        // Audio strictly OFF until explicitly enabled by the user
        soundEnabled = prefs.getBoolean("sound_enabled", false),
        musicEnabled = prefs.getBoolean("music_enabled", false),
        dailyChallengeCompletedDate = prefs.getString("daily_date", "") ?: "",
        dailyStreak = prefs.getInt("daily_streak", 0),
        screenTimeReminderMinutes = prefs.getInt("screen_time_min", 30),
    )

    fun setAgeGroup(ageGroup: AgeGroup) {
        prefs.edit().putString("age_group", ageGroup.id).apply()
        _state.value = _state.value.copy(ageGroup = ageGroup)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
        _state.value = _state.value.copy(soundEnabled = enabled)
    }

    fun setMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("music_enabled", enabled).apply()
        _state.value = _state.value.copy(musicEnabled = enabled)
    }

    fun setPlayerName(name: String) {
        val clean = name.trim().take(18).ifEmpty { "Explorer" }
        prefs.edit().putString("player_name", clean).apply()
        _state.value = _state.value.copy(playerName = clean)
    }

    fun setScreenTimeReminder(minutes: Int) {
        val clamped = minutes.coerceIn(10, 120)
        prefs.edit().putInt("screen_time_min", clamped).apply()
        _state.value = _state.value.copy(screenTimeReminderMinutes = clamped)
    }

    fun markDailyCompleted(todayIso: String) {
        val current = _state.value
        if (current.dailyChallengeCompletedDate == todayIso) return
        val newStreak = current.dailyStreak + 1
        prefs.edit()
            .putString("daily_date", todayIso)
            .putInt("daily_streak", newStreak)
            .apply()
        _state.value = current.copy(dailyChallengeCompletedDate = todayIso, dailyStreak = newStreak)
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _state.value = load()
    }
}
