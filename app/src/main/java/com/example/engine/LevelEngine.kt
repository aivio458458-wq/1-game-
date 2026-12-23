package com.example.engine

import com.example.data.AgeGroup
import com.example.data.DifficultyStage

data class LevelSpec(
    val gameId: String,
    val levelNumber: Int,
    val stage: DifficultyStage,
    val ageGroup: AgeGroup,
    val seed: Int,
    val questionCount: Int,
    val maxHints: Int,
    val complexityFactor: Float, // 0.0 -> 1.0 scaled by level within 1..1000 & age group
    val speedBonusSeconds: Int,
    val targetScorePerItem: Int,
)

/**
 * Pure stateless Level Engine supporting exactly 1000 levels per game without
 * loading all 1000 levels into memory. Every level is generated on demand from
 * its deterministic seed.
 */
object LevelEngine {
    const val TOTAL_LEVELS = 1000

    fun specFor(gameId: String, rawLevel: Int, ageGroup: AgeGroup): LevelSpec {
        val level = rawLevel.coerceIn(1, TOTAL_LEVELS)
        val stage = DifficultyStage.forLevel(level)
        val seed = SeededRandom.hashSeed(gameId, level, ageGroup.id, "wk_v1")
        val normalizedLevel = (level - 1).toFloat() / (TOTAL_LEVELS - 1).toFloat()
        val ageOffset = ageGroup.vocabTier * 0.14f
        val complexity = (normalizedLevel * 0.72f + ageOffset).coerceIn(0.05f, 1.0f)

        val bonusQuestions = when (stage) {
            DifficultyStage.BEGINNER -> 0
            DifficultyStage.EXPLORER -> 0
            DifficultyStage.CHALLENGER -> 1
            DifficultyStage.EXPERT -> 1
            DifficultyStage.MASTER -> 2
        }
        val questionCount = (ageGroup.questionsPerLevel + bonusQuestions).coerceIn(3, 8)
        val targetScorePerItem = 100 + (stage.stageIndex * 25)
        val speedBonusSeconds = (60 - stage.stageIndex * 7 + (3 - ageGroup.vocabTier) * 8).coerceAtLeast(22)

        return LevelSpec(
            gameId = gameId,
            levelNumber = level,
            stage = stage,
            ageGroup = ageGroup,
            seed = seed,
            questionCount = questionCount,
            maxHints = ageGroup.hintCount,
            complexityFactor = complexity,
            speedBonusSeconds = speedBonusSeconds,
            targetScorePerItem = targetScorePerItem,
        )
    }

    fun calculateStars(correctCount: Int, totalCount: Int, mistakes: Int): Int {
        if (totalCount <= 0) return 3
        val ratio = correctCount.toFloat() / totalCount.toFloat()
        return when {
            ratio >= 0.99f && mistakes <= 1 -> 3
            ratio >= 0.75f || mistakes <= 3 -> 2
            else -> 1
        }
    }

    fun levelsInStage(stage: DifficultyStage): IntRange = stage.minLevel..stage.maxLevel
}
