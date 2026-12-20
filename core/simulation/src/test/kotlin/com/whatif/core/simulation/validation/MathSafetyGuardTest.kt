package com.whatif.core.simulation.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MathSafetyGuardTest {

    @Test
    fun `safeDivide guards zero denominator without NaN or Infinity`() {
        val result = MathSafetyGuard.safeDivide(numerator = 100.0, denominator = 0.0, fallback = 42.0)
        assertEquals(42.0, result.value, 0.0)
        assertEquals(MathWarningCode.DIVIDE_BY_ZERO, result.warning)
    }

    @Test
    fun `guardFinite catches NaN and Infinity and caps overflow`() {
        val nanResult = MathSafetyGuard.guardFinite(Double.NaN, fallback = 10.0)
        assertEquals(10.0, nanResult.value, 0.0)
        assertEquals(MathWarningCode.NON_FINITE_RESULT, nanResult.warning)

        val infResult = MathSafetyGuard.guardFinite(Double.POSITIVE_INFINITY, fallback = 10.0)
        assertEquals(10.0, infResult.value, 0.0)
        assertEquals(MathWarningCode.NON_FINITE_RESULT, infResult.warning)

        val hugeResult = MathSafetyGuard.guardFinite(1e20, fallback = 10.0)
        assertEquals(MathSafetyGuard.HARD_ABS_CAP, hugeResult.value, 0.0)
        assertEquals(MathWarningCode.OVERFLOW_CAPPED, hugeResult.warning)
    }

    @Test
    fun `clampIfEnabled enforces min and max bounds cleanly`() {
        val low = MathSafetyGuard.clampIfEnabled(-5.0, minBound = 0.0, maxBound = 100.0, clampToBounds = true, fallback = 50.0)
        assertEquals(0.0, low.value, 0.0)
        assertEquals(MathWarningCode.CLAMPED_MIN, low.warning)

        val high = MathSafetyGuard.clampIfEnabled(145.0, minBound = 0.0, maxBound = 100.0, clampToBounds = true, fallback = 50.0)
        assertEquals(100.0, high.value, 0.0)
        assertEquals(MathWarningCode.CLAMPED_MAX, high.warning)

        val ok = MathSafetyGuard.clampIfEnabled(64.5, minBound = 0.0, maxBound = 100.0, clampToBounds = true, fallback = 50.0)
        assertEquals(64.5, ok.value, 0.0)
        assertNull(ok.warning)
    }
}

