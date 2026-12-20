package com.whatif.core.simulation.random

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomizationEngineTest {

    private val engine = RandomizationEngine()

    @Test
    fun `identical seeds produce bit-for-bit identical sequences`() {
        val rngA = engine.createRng(seed = 42L)
        val rngB = engine.createRng(seed = 42L)

        repeat(500) {
            assertEquals(rngA.nextLong(), rngB.nextLong())
            assertEquals(rngA.nextDouble(), rngB.nextDouble(), 0.0)
        }
    }

    @Test
    fun `zero seed initializes non-degenerate stream`() {
        val rng = engine.createRng(seed = 0L)
        val sample = List(20) { rng.nextLong() }
        assertTrue(sample.distinct().size > 15)
    }

    @Test
    fun `hierarchical iteration seeds are deterministic and distinct across iterations`() {
        val s0a = engine.deriveIterationSeed(masterSeed = 12345L, branchIdHash = 99L, iterationIndex = 0)
        val s0b = engine.deriveIterationSeed(masterSeed = 12345L, branchIdHash = 99L, iterationIndex = 0)
        val s1 = engine.deriveIterationSeed(masterSeed = 12345L, branchIdHash = 99L, iterationIndex = 1)
        val sOtherBranch = engine.deriveIterationSeed(masterSeed = 12345L, branchIdHash = 100L, iterationIndex = 0)

        assertEquals(s0a, s0b)
        assertNotEquals(s0a, s1)
        assertNotEquals(s0a, sOtherBranch)
    }

    @Test
    fun `uniform and triangular samplers stay strictly within declared bounds`() {
        val rng = engine.createRng(seed = 777L)
        repeat(1_000) {
            val u = engine.sampleUniform(10.0, 25.0, rng)
            assertTrue("Uniform out of bounds: $u", u in 10.0..25.0)

            val t = engine.sampleTriangular(min = 5.0, mode = 12.0, max = 20.0, rng = rng)
            assertTrue("Triangular out of bounds: $t", t in 5.0..20.0)
        }
    }

    @Test
    fun `normal sampler yields finite values centered near mean`() {
        val rng = engine.createRng(seed = 2026L)
        val samples = List(2_000) { engine.sampleNormal(mean = 100.0, stdDev = 15.0, rng = rng) }
        assertTrue(samples.all { it.isFinite() })
        val empiricalMean = samples.average()
        assertEquals(100.0, empiricalMean, 2.0)
    }
}

