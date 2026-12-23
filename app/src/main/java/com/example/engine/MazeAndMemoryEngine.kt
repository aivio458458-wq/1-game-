package com.example.engine

import com.example.data.AgeGroup
import com.example.data.DifficultyStage

data class MemoryCard(
    val id: Int,
    val pairKey: String,
    val display: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false,
)

data class MazeGrid(
    val rows: Int,
    val cols: Int,
    // Each cell bitmask: 1=N, 2=E, 4=S, 8=W walls present
    val walls: Array<IntArray>,
    val startRow: Int = 0,
    val startCol: Int = 0,
    val goalRow: Int = rows - 1,
    val goalCol: Int = cols - 1,
)

data class SpotDifferenceRound(
    val cols: Int,
    val rows: Int,
    val mainEmoji: String,
    val oddEmoji: String,
    val oddIndex: Int,
)

data class PatternRound(
    val sequence: List<String>,
    val expectedNext: String,
    val choices: List<String>,
)

object MazeAndMemoryEngine {

    const val WALL_NORTH = 1
    const val WALL_EAST = 2
    const val WALL_SOUTH = 4
    const val WALL_WEST = 8

    fun generateMemoryDeck(spec: LevelSpec): List<MemoryCard> {
        val rng = SeededRandom(spec.seed)
        val pairCount = when {
            spec.ageGroup == AgeGroup.AGE_5_6 -> if (spec.stage.stageIndex <= 1) 4 else 6
            spec.stage == DifficultyStage.BEGINNER -> 6
            spec.stage == DifficultyStage.EXPLORER -> 6
            else -> 8
        }
        val cards = mutableListOf<MemoryCard>()
        if (spec.gameId == "letter_match") {
            val chosen = rng.shuffled(KnowledgeBank.letterPairs).take(pairCount)
            chosen.forEachIndexed { idx, (upper, lower) ->
                cards.add(MemoryCard(id = idx * 2, pairKey = upper, display = upper))
                cards.add(MemoryCard(id = idx * 2 + 1, pairKey = upper, display = lower))
            }
        } else {
            val chosen = rng.shuffled(KnowledgeBank.memoryIconPool).take(pairCount)
            chosen.forEachIndexed { idx, emoji ->
                cards.add(MemoryCard(id = idx * 2, pairKey = emoji, display = emoji))
                cards.add(MemoryCard(id = idx * 2 + 1, pairKey = emoji, display = emoji))
            }
        }
        return rng.shuffled(cards)
    }

    /**
     * Generates a guaranteed-solvable perfect maze using iterative recursive backtracking.
     */
    fun generateMaze(spec: LevelSpec): MazeGrid {
        val rng = SeededRandom(spec.seed)
        val size = when (spec.ageGroup) {
            AgeGroup.AGE_5_6 -> 5 + (spec.stage.stageIndex / 2).coerceAtMost(1)
            AgeGroup.AGE_7_8 -> 5 + (spec.stage.stageIndex / 2).coerceAtMost(2)
            AgeGroup.AGE_9_10 -> 6 + (spec.stage.stageIndex / 2).coerceAtMost(2)
            AgeGroup.AGE_11_12 -> 7 + (spec.stage.stageIndex / 2).coerceAtMost(2)
        }
        val rows = size
        val cols = size
        val allWalls = WALL_NORTH or WALL_EAST or WALL_SOUTH or WALL_WEST
        val walls = Array(rows) { IntArray(cols) { allWalls } }
        val visited = Array(rows) { BooleanArray(cols) }

        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(0 to 0)
        visited[0][0] = true

        val dirs = listOf(
            Triple(-1, 0, WALL_NORTH to WALL_SOUTH),
            Triple(0, 1, WALL_EAST to WALL_WEST),
            Triple(1, 0, WALL_SOUTH to WALL_NORTH),
            Triple(0, -1, WALL_WEST to WALL_EAST),
        )

        while (stack.isNotEmpty()) {
            val (r, c) = stack.last()
            val neighbors = dirs.mapNotNull { (dr, dc, bits) ->
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until rows && nc in 0 until cols && !visited[nr][nc]) {
                    Triple(nr, nc, bits)
                } else null
            }
            if (neighbors.isEmpty()) {
                stack.removeLast()
            } else {
                val (nr, nc, bits) = rng.pick(neighbors)
                walls[r][c] = walls[r][c] and bits.first.inv()
                walls[nr][nc] = walls[nr][nc] and bits.second.inv()
                visited[nr][nc] = true
                stack.addLast(nr to nc)
            }
        }
        return MazeGrid(rows = rows, cols = cols, walls = walls)
    }

    fun generateSpotDifference(spec: LevelSpec): List<SpotDifferenceRound> {
        val rng = SeededRandom(spec.seed)
        return List(spec.questionCount) { idx ->
            val rRng = SeededRandom(SeededRandom.hashSeed(spec.seed, "spot", idx))
            val cols = if (spec.ageGroup == AgeGroup.AGE_5_6 && idx < 2) 3 else 4
            val rows = (3 + spec.stage.stageIndex / 2).coerceAtMost(5)
            val pair = rng.pick(KnowledgeBank.oddOnePairs)
            val flip = rRng.nextInt(2) == 0
            val main = if (flip) pair.first else pair.second
            val odd = if (flip) pair.second else pair.first
            SpotDifferenceRound(
                cols = cols,
                rows = rows,
                mainEmoji = main,
                oddEmoji = odd,
                oddIndex = rRng.nextInt(cols * rows),
            )
        }
    }

    fun generatePatterns(spec: LevelSpec): List<PatternRound> {
        val symbols = listOf("🔴", "🔵", "🟡", "🟢", "⭐", "💎", "🔺", "💜")
        return List(spec.questionCount) { idx ->
            val rng = SeededRandom(SeededRandom.hashSeed(spec.seed, "pat", idx))
            val baseLen = if (spec.ageGroup == AgeGroup.AGE_5_6) 2 else if (spec.stage.stageIndex >= 2) 3 else 2
            val unit = rng.shuffled(symbols).take(baseLen)
            val shownLen = baseLen * 2 + rng.nextInt(baseLen)
            val seq = List(shownLen) { unit[it % baseLen] }
            val expected = unit[shownLen % baseLen]
            val distractors = rng.shuffled(symbols.filter { it != expected }).take(3)
            val finalChoices = rng.shuffled(distractors + expected)
            PatternRound(seq, expected, finalChoices)
        }
    }
}
