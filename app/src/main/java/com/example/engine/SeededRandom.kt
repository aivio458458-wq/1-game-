package com.example.engine

/**
 * Deterministic 32-bit PRNG (Mulberry32) so every (gameId, levelNumber, ageGroup)
 * yields the exact same reproducible challenge offline without pre-storing 1000 levels.
 */
class SeededRandom(seed: Int) {
    private var state: Int = if (seed == 0) 0x6D2B79F5 else seed

    fun nextDouble(): Double {
        state += 0x6D2B79F5
        var t = state
        t = (t xor (t ushr 15)) * (t or 1)
        t = t xor (t + ((t xor (t ushr 7)) * (t or 61)))
        val out = (t xor (t ushr 14)).toLong() and 0xFFFFFFFFL
        return out.toDouble() / 4294967296.0
    }

    fun nextInt(bound: Int): Int {
        if (bound <= 1) return 0
        return (nextDouble() * bound).toInt().coerceIn(0, bound - 1)
    }

    fun nextInt(minInclusive: Int, maxInclusive: Int): Int {
        if (maxInclusive <= minInclusive) return minInclusive
        return minInclusive + nextInt(maxInclusive - minInclusive + 1)
    }

    fun <T> pick(items: List<T>): T = items[nextInt(items.size)]

    fun <T> shuffled(items: List<T>): List<T> {
        val copy = items.toMutableList()
        for (i in copy.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val tmp = copy[i]
            copy[i] = copy[j]
            copy[j] = tmp
        }
        return copy
    }

    companion object {
        fun hashSeed(vararg parts: Any): Int {
            var h = 2166136261L.toInt()
            for (part in parts) {
                val str = part.toString()
                for (ch in str) {
                    h = h xor ch.code
                    h *= 16777619
                }
                h = h xor 0x9E3779B9.toInt()
            }
            return h
        }
    }
}
