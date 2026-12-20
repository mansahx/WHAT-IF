package com.whatif.core.simulation.validation

import kotlin.math.abs

enum class MathWarningCode {
    DIVIDE_BY_ZERO,
    NON_FINITE_RESULT,
    OVERFLOW_CAPPED,
    CLAMPED_MIN,
    CLAMPED_MAX,
}

data class SafeMathResult(
    val value: Double,
    val warning: MathWarningCode? = null,
)

/**
 * Pure-Kotlin numerical integrity guard preventing NaN, Infinity, division by zero,
 * and runaway exponential overflow during discrete-time rule execution.
 */
object MathSafetyGuard {
    const val EPSILON = 1e-12
    const val HARD_ABS_CAP = 1e15

    fun safeDivide(numerator: Double, denominator: Double, fallback: Double): SafeMathResult {
        if (abs(denominator) < EPSILON) {
            return SafeMathResult(value = fallback, warning = MathWarningCode.DIVIDE_BY_ZERO)
        }
        return guardFinite(numerator / denominator, fallback)
    }

    fun guardFinite(candidate: Double, fallback: Double): SafeMathResult {
        if (candidate.isNaN() || candidate.isInfinite()) {
            return SafeMathResult(value = fallback, warning = MathWarningCode.NON_FINITE_RESULT)
        }
        if (candidate > HARD_ABS_CAP) {
            return SafeMathResult(value = HARD_ABS_CAP, warning = MathWarningCode.OVERFLOW_CAPPED)
        }
        if (candidate < -HARD_ABS_CAP) {
            return SafeMathResult(value = -HARD_ABS_CAP, warning = MathWarningCode.OVERFLOW_CAPPED)
        }
        return SafeMathResult(value = candidate)
    }

    fun clampIfEnabled(
        candidate: Double,
        minBound: Double?,
        maxBound: Double?,
        clampToBounds: Boolean,
        fallback: Double,
    ): SafeMathResult {
        val guarded = guardFinite(candidate, fallback)
        if (!clampToBounds) return guarded

        val value = guarded.value
        if (minBound != null && value < minBound) {
            return SafeMathResult(value = minBound, warning = MathWarningCode.CLAMPED_MIN)
        }
        if (maxBound != null && value > maxBound) {
            return SafeMathResult(value = maxBound, warning = MathWarningCode.CLAMPED_MAX)
        }
        return guarded
    }
}

