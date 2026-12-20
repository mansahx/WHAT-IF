package com.whatif.core.simulation.random

import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sqrt

/**
 * Pure-Kotlin SplitMix64 generator used exclusively for deterministic 64-bit seed mixing.
 */
class SplitMix64(private var state: Long) {
    fun nextLong(): Long {
        state += -7046029254386353131L // 0x9E3779B97F4A7C15UL
        var z = state
        z = (z xor (z ushr 30)) * -4658895280553007687L // 0xBF58476D1CE4E5B9UL
        z = (z xor (z ushr 27)) * -7723592293110705685L // 0x94D049BB133111EBUL
        return z xor (z ushr 31)
    }
}

/**
 * Self-contained, platform-independent Xoshiro256** PRNG ensuring bit-for-bit
 * identical sequences across Android devices and JVM versions.
 */
class Xoshiro256StarStar private constructor(
    private var s0: Long,
    private var s1: Long,
    private var s2: Long,
    private var s3: Long,
) {
    fun nextLong(): Long {
        val result = rotl(s1 * 5L, 7) * 9L
        val t = s1 shl 17
        s2 = s2 xor s0
        s3 = s3 xor s1
        s1 = s1 xor s2
        s0 = s0 xor s3
        s2 = s2 xor t
        s3 = rotl(s3, 45)
        return result
    }

    /** Returns a uniform Double in [0.0, 1.0). */
    fun nextDouble(): Double = (nextLong() ushr 11) * DOUBLE_UNIT

    /** Returns a uniform Double in [min, max). */
    fun nextDouble(min: Double, max: Double): Double {
        if (max <= min) return min
        return min + nextDouble() * (max - min)
    }

    private fun rotl(x: Long, k: Int): Long = (x shl k) or (x ushr (64 - k))

    companion object {
        private const val DOUBLE_UNIT = 1.0 / (1L shl 53)

        fun fromSeed(seed: Long): Xoshiro256StarStar {
            val mixer = SplitMix64(seed)
            var a = mixer.nextLong()
            var b = mixer.nextLong()
            var c = mixer.nextLong()
            var d = mixer.nextLong()
            if (a == 0L && b == 0L && c == 0L && d == 0L) {
                a = 1L
            }
            return Xoshiro256StarStar(a, b, c, d)
        }
    }
}

/**
 * Provides deterministic PRNG construction, thread-order-independent Monte Carlo sub-seeds,
 * and standard exploratory probability distribution samplers.
 */
class RandomizationEngine {

    fun createRng(seed: Long): Xoshiro256StarStar = Xoshiro256StarStar.fromSeed(seed)

    fun deriveIterationSeed(masterSeed: Long, branchIdHash: Long, iterationIndex: Int): Long {
        val mixed = masterSeed xor (branchIdHash * GOLDEN_GAMMA) xor (iterationIndex.toLong() + 1L)
        return SplitMix64(mixed).nextLong()
    }

    fun sampleUniform(min: Double, max: Double, rng: Xoshiro256StarStar): Double =
        rng.nextDouble(min, max)

    fun sampleTriangular(min: Double, mode: Double, max: Double, rng: Xoshiro256StarStar): Double {
        if (max <= min) return min
        val clampedMode = mode.coerceIn(min, max)
        val u = rng.nextDouble()
        val f = (clampedMode - min) / (max - min)
        return if (u < f) {
            min + sqrt(u * (max - min) * (clampedMode - min))
        } else {
            max - sqrt((1.0 - u) * (max - min) * (max - clampedMode))
        }
    }

    fun sampleNormal(mean: Double, stdDev: Double, rng: Xoshiro256StarStar): Double {
        if (stdDev <= 0.0) return mean
        val u1 = rng.nextDouble().coerceAtLeast(1e-12)
        val u2 = rng.nextDouble()
        val z0 = sqrt(-2.0 * ln(u1)) * cos(2.0 * Math.PI * u2)
        return mean + stdDev * z0
    }

    companion object {
        private const val GOLDEN_GAMMA = -7046029254386353131L // 0x9E3779B97F4A7C15UL
    }
}

