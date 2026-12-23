package com.example.data

import androidx.compose.ui.graphics.Color

enum class AgeGroup(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val vocabTier: Int,
    val maxAddNumber: Int,
    val maxMulNumber: Int,
    val hintCount: Int,
    val questionsPerLevel: Int,
) {
    AGE_5_6(
        id = "5-6",
        label = "5–6 years",
        shortLabel = "5–6",
        description = "Simple words, small numbers & extra hints",
        vocabTier = 0,
        maxAddNumber = 12,
        maxMulNumber = 5,
        hintCount = 4,
        questionsPerLevel = 4,
    ),
    AGE_7_8(
        id = "7-8",
        label = "7–8 years",
        shortLabel = "7–8",
        description = "Growing puzzles, sums & everyday science",
        vocabTier = 1,
        maxAddNumber = 35,
        maxMulNumber = 9,
        hintCount = 3,
        questionsPerLevel = 5,
    ),
    AGE_9_10(
        id = "9-10",
        label = "9–10 years",
        shortLabel = "9–10",
        description = "Multi-step math, geography & clever words",
        vocabTier = 2,
        maxAddNumber = 90,
        maxMulNumber = 12,
        hintCount = 2,
        questionsPerLevel = 5,
    ),
    AGE_11_12(
        id = "11-12",
        label = "11–12 years",
        shortLabel = "11–12",
        description = "Master trivia, logic & bigger numbers",
        vocabTier = 3,
        maxAddNumber = 200,
        maxMulNumber = 15,
        hintCount = 2,
        questionsPerLevel = 6,
    );

    companion object {
        fun fromId(id: String): AgeGroup = entries.firstOrNull { it.id == id } ?: AGE_7_8
    }
}

enum class DifficultyStage(
    val id: String,
    val label: String,
    val minLevel: Int,
    val maxLevel: Int,
    val stageIndex: Int,
    val badgeEmoji: String,
    val colorHex: Long,
) {
    BEGINNER("beginner", "Beginner", 1, 200, 0, "🌱", 0xFF10B981),
    EXPLORER("explorer", "Explorer", 201, 400, 1, "🧭", 0xFF06B6D4),
    CHALLENGER("challenger", "Challenger", 401, 600, 2, "⚡", 0xFFF59E0B),
    EXPERT("expert", "Expert", 601, 800, 3, "🔥", 0xFFF97316),
    MASTER("master", "Master", 801, 1000, 4, "👑", 0xFF8B5CF6);

    val color: Color get() = Color(colorHex)

    companion object {
        fun forLevel(level: Int): DifficultyStage = when (level.coerceIn(1, 1000)) {
            in 1..200 -> BEGINNER
            in 201..400 -> EXPLORER
            in 401..600 -> CHALLENGER
            in 601..800 -> EXPERT
            else -> MASTER
        }
    }
}

enum class WorldId(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentHex: Long,
    val secondaryHex: Long,
) {
    ABC_KINGDOM("abc", "ABC Kingdom", "Letters, phonics & spelling", "🔤", 0xFFFF5C7C, 0xFFFFA3B5),
    MATH_MAGIC("math", "Math Magic", "Numbers, sums & speed races", "🔢", 0xFF2563EB, 0xFF60A5FA),
    SCIENCE_LAB("science", "Science Lab", "Space, animals & nature", "🔬", 0xFF10B981, 0xFF34D399),
    WORLD_EXPLORER("world", "World Explorer", "Flags, oceans & landmarks", "🌍", 0xFF06B6D4, 0xFF67E8F9),
    GAME_ZONE("zone", "Game Zone", "Memory, mazes & sorting", "🎮", 0xFF8B5CF6, 0xFFC084FC),
    STORY_WORLD("story", "Story World", "Tales & reading quests", "📚", 0xFFF59E0B, 0xFFFDE047),
    CREATIVE_STUDIO("creative", "Creative Studio", "Draw, color & design art", "🎨", 0xFFEC4899, 0xFFF472B6),
    QUIZ_ARENA("quiz", "Quiz Arena", "Fast trivia across topics", "🏆", 0xFFF97316, 0xFFFDBA74);

    val accent: Color get() = Color(accentHex)
    val secondary: Color get() = Color(secondaryHex)
}

enum class GameEngineType {
    QUIZ_MCQ,
    COUNTING,
    WORD_BUILDER,
    MISSING_LETTER,
    MEMORY_MATCH,
    MAZE,
    SMART_SORTER,
    SPOT_DIFFERENCE,
    STORY_READER,
    DRAWING_CANVAS,
    COLORING_WORLD,
    SHAPE_DESIGNER,
    PATTERN_MAKER,
    EMOJI_ART,
    MATH_RACE,
}

data class GameDefinition(
    val id: String,
    val worldId: WorldId,
    val title: String,
    val shortDescription: String,
    val howToPlay: String,
    val emoji: String,
    val engineType: GameEngineType,
    val isFeatured: Boolean = false,
)

data class AchievementInfo(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val targetCount: Int,
    val category: String,
)

enum class AppScreen {
    HOME,
    WORLDS,
    LEVEL_SELECT,
    GAME_PLAY,
    ACHIEVEMENTS,
    SETTINGS,
}

data class PlayerPreferences(
    val playerName: String = "Explorer",
    val ageGroup: AgeGroup = AgeGroup.AGE_7_8,
    val soundEnabled: Boolean = false,
    val musicEnabled: Boolean = false,
    val dailyChallengeCompletedDate: String = "",
    val dailyStreak: Int = 0,
    val screenTimeReminderMinutes: Int = 30,
)
