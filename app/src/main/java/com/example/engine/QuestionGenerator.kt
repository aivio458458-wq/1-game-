package com.example.engine

import com.example.data.AgeGroup
import com.example.data.DifficultyStage
import kotlin.math.abs

data class QuizQuestion(
    val prompt: String,
    val visualEmoji: String,
    val options: List<String>,
    val correctAnswer: String,
    val hint: String,
    val countVisualEmoji: String? = null,
    val countVisualTotal: Int = 0,
)

data class WordPuzzle(
    val targetWord: String,
    val clue: String,
    val emoji: String,
    val missingIndex: Int,
    val scrambledLetters: List<Char>,
    val missingChoices: List<Char>,
)

data class SortChallengeItem(
    val label: String,
    val emoji: String,
    val belongsToFirst: Boolean,
)

data class SortRound(
    val firstLabel: String,
    val firstEmoji: String,
    val secondLabel: String,
    val secondEmoji: String,
    val items: List<SortChallengeItem>,
)

object QuestionGenerator {

    fun generateQuizQuestions(spec: LevelSpec): List<QuizQuestion> {
        val rng = SeededRandom(spec.seed)
        return List(spec.questionCount) { idx ->
            val qRng = SeededRandom(SeededRandom.hashSeed(spec.seed, "q", idx))
            when (spec.gameId) {
                "alphabet_adventure" -> makeAlphabetQuestion(qRng, spec)
                "spelling_stars" -> makeSpellingQuestion(qRng, spec)
                "picture_vocabulary" -> makePictureVocabQuestion(qRng, spec)
                "number_counting" -> makeCountingQuestion(qRng, spec)
                "addition_adventure" -> makeAdditionQuestion(qRng, spec)
                "subtraction_quest" -> makeSubtractionQuestion(qRng, spec)
                "multiplication_master" -> makeMultiplicationQuestion(qRng, spec)
                "division_challenge" -> makeDivisionQuestion(qRng, spec)
                "number_sequence" -> makeSequenceQuestion(qRng, spec)
                "math_race", "quiz_math" -> makeMixedMathQuestion(qRng, spec, idx)
                "brain_battle" -> if (idx % 2 == 0) makeMixedMathQuestion(qRng, spec, idx) else makeTriviaQuestion(qRng, spec, null)
                "animal_explorer", "quiz_animals" -> makeTriviaQuestion(qRng, spec, "animals")
                "human_body" -> makeTriviaQuestion(qRng, spec, "human_body")
                "space_explorer", "quiz_space" -> makeTriviaQuestion(qRng, spec, "space")
                "plant_world" -> makeTriviaQuestion(qRng, spec, "plants")
                "weather_wonders" -> makeTriviaQuestion(qRng, spec, "weather")
                "flag_finder" -> makeTriviaQuestion(qRng, spec, "flags")
                "country_quest" -> makeTriviaQuestion(qRng, spec, "countries")
                "ocean_adventure" -> makeTriviaQuestion(qRng, spec, "oceans")
                "continent_challenge" -> makeTriviaQuestion(qRng, spec, "continents")
                "landmark_explorer" -> makeTriviaQuestion(qRng, spec, "landmarks")
                "quiz_english" -> makeTriviaQuestion(qRng, spec, "english")
                "quiz_science" -> makeTriviaQuestion(qRng, spec, listOf("animals", "human_body", "space", "plants", "weather")[qRng.nextInt(5)])
                "quiz_geography" -> makeTriviaQuestion(qRng, spec, listOf("flags", "countries", "oceans", "continents", "landmarks")[qRng.nextInt(5)])
                "puzzle_planet", "quiz_general" -> makeTriviaQuestion(qRng, spec, listOf("general", "english", "animals", "space", "countries")[qRng.nextInt(5)])
                else -> makeMixedMathQuestion(qRng, spec, rng.nextInt(10))
            }
        }
    }

    private fun makeAlphabetQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val letters = KnowledgeBank.alphabetWords.keys.toList()
        val target = rng.pick(letters)
        val (word, emoji) = KnowledgeBank.alphabetWords.getValue(target)
        val distractors = rng.shuffled(letters.filter { it != target }).take(3).map { it.toString() }
        val options = rng.shuffled(distractors + target.toString())
        val prompt = if (spec.ageGroup == AgeGroup.AGE_5_6) {
            "Which letter starts $word?"
        } else {
            "Find the starting letter for \"$word\""
        }
        return QuizQuestion(prompt, emoji, options, target.toString(), "Say \"$word\" out loud!")
    }

    private fun makeSpellingQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val pool = KnowledgeBank.vocabItems.filter { it.tier <= spec.ageGroup.vocabTier + 1 }.ifEmpty { KnowledgeBank.vocabItems }
        val item = rng.pick(pool)
        val correct = item.word
        val wrongs = mutableSetOf<String>()
        val vowels = listOf('A', 'E', 'I', 'O', 'U')
        var attempts = 0
        while (wrongs.size < 3 && attempts < 30) {
            attempts++
            val chars = correct.toMutableList()
            val pos = rng.nextInt(chars.size)
            val alt = if (attempts % 2 == 0 && chars.size >= 3) {
                val swap = (pos + 1) % chars.size
                val t = chars[pos]; chars[pos] = chars[swap]; chars[swap] = t
                chars.joinToString("")
            } else {
                chars[pos] = rng.pick(vowels)
                chars.joinToString("")
            }
            if (alt != correct) wrongs.add(alt)
        }
        while (wrongs.size < 3) {
            wrongs.add(correct.reversed() + wrongs.size)
        }
        return QuizQuestion(
            prompt = "Pick the right spelling!\n${item.clue}",
            visualEmoji = item.emoji,
            options = rng.shuffled(wrongs.toList() + correct),
            correctAnswer = correct,
            hint = "Starts with '${correct.first()}' and has ${correct.length} letters.",
        )
    }

    private fun makePictureVocabQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val pool = KnowledgeBank.vocabItems.filter { it.tier <= spec.ageGroup.vocabTier + 1 }.ifEmpty { KnowledgeBank.vocabItems }
        val target = rng.pick(pool)
        val distractors = rng.shuffled(pool.filter { it.word != target.word }).take(3).map { it.word }
        return QuizQuestion(
            prompt = "What is this picture?",
            visualEmoji = target.emoji,
            options = rng.shuffled(distractors + target.word),
            correctAnswer = target.word,
            hint = target.clue,
        )
    }

    private fun makeCountingQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val maxItems = when (spec.ageGroup) {
            AgeGroup.AGE_5_6 -> (6 + spec.stage.stageIndex * 2).coerceAtMost(14)
            AgeGroup.AGE_7_8 -> (9 + spec.stage.stageIndex * 2).coerceAtMost(18)
            AgeGroup.AGE_9_10 -> (12 + spec.stage.stageIndex * 2).coerceAtMost(20)
            AgeGroup.AGE_11_12 -> (14 + spec.stage.stageIndex * 2).coerceAtMost(24)
        }
        val count = rng.nextInt(2, maxItems)
        val itemEmoji = rng.pick(listOf("🍎", "⭐", "🎈", "🍓", "🦋", "🐟", "🌼", "🍪", "🚀", "🐝"))
        val options = buildNumericOptions(rng, count, minVal = 1)
        return QuizQuestion(
            prompt = "How many items can you count?",
            visualEmoji = itemEmoji,
            options = options,
            correctAnswer = count.toString(),
            hint = "Count carefully row by row!",
            countVisualEmoji = itemEmoji,
            countVisualTotal = count,
        )
    }

    private fun makeAdditionQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val maxN = (spec.ageGroup.maxAddNumber + spec.stage.stageIndex * (spec.ageGroup.maxAddNumber / 2))
            .coerceAtMost(500)
        val a = rng.nextInt(1, maxN)
        val b = rng.nextInt(1, maxN)
        val answer = a + b
        return QuizQuestion(
            prompt = "$a + $b = ?",
            visualEmoji = "➕",
            options = buildNumericOptions(rng, answer, minVal = 1),
            correctAnswer = answer.toString(),
            hint = "Start at $a and count forward $b more!",
        )
    }

    private fun makeSubtractionQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val maxN = (spec.ageGroup.maxAddNumber + spec.stage.stageIndex * (spec.ageGroup.maxAddNumber / 2))
            .coerceAtMost(500)
        val a = rng.nextInt(3, maxN.coerceAtLeast(4))
        val b = rng.nextInt(1, a - 1)
        val answer = a - b
        return QuizQuestion(
            prompt = "$a − $b = ?",
            visualEmoji = "➖",
            options = buildNumericOptions(rng, answer, minVal = 0),
            correctAnswer = answer.toString(),
            hint = "Count backward $b steps from $a.",
        )
    }

    private fun makeMultiplicationQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val maxM = (spec.ageGroup.maxMulNumber + spec.stage.stageIndex * 2).coerceAtMost(20)
        val a = rng.nextInt(2, maxM)
        val b = rng.nextInt(1, maxM.coerceAtMost(12))
        val answer = a * b
        return QuizQuestion(
            prompt = "$a × $b = ?",
            visualEmoji = "✖️",
            options = buildNumericOptions(rng, answer, minVal = 1),
            correctAnswer = answer.toString(),
            hint = "Think of $a groups of $b!",
        )
    }

    private fun makeDivisionQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val maxDiv = (spec.ageGroup.maxMulNumber + spec.stage.stageIndex).coerceAtMost(15)
        val divisor = rng.nextInt(2, maxDiv.coerceAtLeast(3))
        val quotient = rng.nextInt(1, maxDiv.coerceAtLeast(4))
        val dividend = divisor * quotient
        return QuizQuestion(
            prompt = "$dividend ÷ $divisor = ?",
            visualEmoji = "➗",
            options = buildNumericOptions(rng, quotient, minVal = 1),
            correctAnswer = quotient.toString(),
            hint = "What number times $divisor equals $dividend?",
        )
    }

    private fun makeSequenceQuestion(rng: SeededRandom, spec: LevelSpec): QuizQuestion {
        val step = rng.nextInt(2, 4 + spec.stage.stageIndex * 2 + spec.ageGroup.vocabTier)
        val start = rng.nextInt(1, 15 + spec.stage.stageIndex * 6)
        val useDoubling = spec.levelNumber > 300 && spec.ageGroup.vocabTier >= 1 && rng.nextInt(4) == 0
        val terms = if (useDoubling) {
            val base = rng.nextInt(1, 5)
            listOf(base, base * 2, base * 4, base * 8, base * 16)
        } else {
            List(5) { start + it * step }
        }
        val missingPos = rng.nextInt(2, 4)
        val answer = terms[missingPos]
        val seqText = terms.mapIndexed { i, n -> if (i == missingPos) "❓" else n.toString() }.joinToString("  •  ")
        return QuizQuestion(
            prompt = "Find the missing number:\n$seqText",
            visualEmoji = "📈",
            options = buildNumericOptions(rng, answer, minVal = 0),
            correctAnswer = answer.toString(),
            hint = if (useDoubling) "Each number doubles!" else "The jump between neighbors is +$step.",
        )
    }

    private fun makeMixedMathQuestion(rng: SeededRandom, spec: LevelSpec, idx: Int): QuizQuestion {
        return when (idx % 4) {
            0 -> makeAdditionQuestion(rng, spec)
            1 -> makeSubtractionQuestion(rng, spec)
            2 -> if (spec.ageGroup == AgeGroup.AGE_5_6) makeCountingQuestion(rng, spec) else makeMultiplicationQuestion(rng, spec)
            else -> if (spec.ageGroup == AgeGroup.AGE_5_6) makeAdditionQuestion(rng, spec) else makeDivisionQuestion(rng, spec)
        }
    }

    private fun makeTriviaQuestion(rng: SeededRandom, spec: LevelSpec, topic: String?): QuizQuestion {
        val byTopic = if (topic == null) KnowledgeBank.triviaBank else KnowledgeBank.triviaBank.filter { it.topic == topic }
        val ageMatched = byTopic.filter { it.minTier <= spec.ageGroup.vocabTier + 1 }
        val pool = ageMatched.ifEmpty { byTopic.ifEmpty { KnowledgeBank.triviaBank } }
        val item = pool[(spec.levelNumber + rng.nextInt(pool.size)) % pool.size]
        val options = rng.shuffled(item.distractors.take(3) + item.answer)
        return QuizQuestion(
            prompt = item.prompt,
            visualEmoji = item.emoji,
            options = options,
            correctAnswer = item.answer,
            hint = item.hint,
        )
    }

    fun generateWordPuzzles(spec: LevelSpec): List<WordPuzzle> {
        val pool = KnowledgeBank.vocabItems.filter { it.tier <= spec.ageGroup.vocabTier + 1 }.ifEmpty { KnowledgeBank.vocabItems }
        return List(spec.questionCount.coerceAtMost(5)) { idx ->
            val rng = SeededRandom(SeededRandom.hashSeed(spec.seed, "word", idx))
            val item = pool[(spec.levelNumber * 3 + idx + rng.nextInt(pool.size)) % pool.size]
            val missingIndex = rng.nextInt(item.word.length)
            val missingChar = item.word[missingIndex]
            val alphabet = ('A'..'Z').filter { it != missingChar }
            val choices = rng.shuffled(rng.shuffled(alphabet).take(3) + missingChar)
            var scrambled = rng.shuffled(item.word.toList())
            if (scrambled.joinToString("") == item.word && scrambled.size > 1) {
                scrambled = scrambled.reversed()
            }
            WordPuzzle(
                targetWord = item.word,
                clue = item.clue,
                emoji = item.emoji,
                missingIndex = missingIndex,
                scrambledLetters = scrambled,
                missingChoices = choices,
            )
        }
    }

    fun generateSortRound(spec: LevelSpec): SortRound {
        val rng = SeededRandom(spec.seed)
        val (catA, catB) = rng.pick(KnowledgeBank.sorterSets)
        val count = (spec.questionCount + 1).coerceIn(5, 8)
        val all = (catA.items.map { SortChallengeItem(it.first, it.second, true) } +
            catB.items.map { SortChallengeItem(it.first, it.second, false) })
        return SortRound(
            firstLabel = catA.name,
            firstEmoji = catA.emoji,
            secondLabel = catB.name,
            secondEmoji = catB.emoji,
            items = rng.shuffled(all).take(count),
        )
    }

    fun generateStories(spec: LevelSpec): List<StoryItem> {
        val themed = KnowledgeBank.stories.filter { it.theme == spec.gameId }.ifEmpty { KnowledgeBank.stories }
        val rng = SeededRandom(spec.seed)
        return List(2) { idx -> themed[(spec.levelNumber + idx + rng.nextInt(themed.size)) % themed.size] }
    }

    private fun buildNumericOptions(rng: SeededRandom, answer: Int, minVal: Int): List<String> {
        val set = mutableSetOf(answer)
        var tries = 0
        val spread = maxOf(4, abs(answer) / 4 + 3)
        while (set.size < 4 && tries < 40) {
            tries++
            val delta = rng.nextInt(1, spread) * (if (rng.nextInt(2) == 0) 1 else -1)
            val candidate = (answer + delta).coerceAtLeast(minVal)
            if (candidate != answer) set.add(candidate)
        }
        var filler = minVal
        while (set.size < 4) {
            if (filler != answer) set.add(filler)
            filler++
        }
        return rng.shuffled(set.map { it.toString() })
    }
}
