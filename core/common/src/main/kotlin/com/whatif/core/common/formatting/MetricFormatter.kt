package com.whatif.core.common.formatting

import java.util.Locale
import kotlin.math.abs

/**
 * Scientific and compact numeric formatter aligned with TYPOGRAPHY.md.
 */
object MetricFormatter {
    fun formatCompact(value: Double, unit: String = "", locale: Locale = Locale.US): String {
        val absVal = abs(value)
        val formatted = when {
            value.isNaN() || value.isInfinite() -> "—"
            absVal >= 1e12 -> String.format(locale, "%.2e", value)
            absVal >= 1e9 -> String.format(locale, "%.2fB", value / 1e9)
            absVal >= 1e6 -> String.format(locale, "%.2fM", value / 1e6)
            absVal >= 1e3 -> String.format(locale, "%,.1f", value)
            absVal == 0.0 -> "0"
            absVal < 0.01 -> String.format(locale, "%.4f", value)
            absVal % 1.0 == 0.0 -> String.format(locale, "%,.0f", value)
            else -> String.format(locale, "%,.2f", value)
        }
        return if (unit.isBlank()) formatted else "$formatted $unit"
    }

    fun formatPercentDelta(deltaPercent: Double, locale: Locale = Locale.US): String {
        if (deltaPercent.isNaN() || deltaPercent.isInfinite()) return "N/A"
        val sign = if (deltaPercent > 0) "+" else ""
        return String.format(locale, "%s%.1f%%", sign, deltaPercent)
    }
}

