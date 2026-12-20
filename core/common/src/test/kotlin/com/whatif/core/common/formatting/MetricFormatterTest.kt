package com.whatif.core.common.formatting

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class MetricFormatterTest {

    @Test
    fun `formatCompact formats integers, millions, scientific values, and non-finite safely`() {
        assertEquals("0", MetricFormatter.formatCompact(0.0, locale = Locale.US))
        assertEquals("42 USD", MetricFormatter.formatCompact(42.0, unit = "USD", locale = Locale.US))
        assertEquals("1.50M", MetricFormatter.formatCompact(1_500_000.0, locale = Locale.US))
        assertEquals("2.40B", MetricFormatter.formatCompact(2_400_000_000.0, locale = Locale.US))
        assertEquals("—", MetricFormatter.formatCompact(Double.NaN, locale = Locale.US))
    }

    @Test
    fun `formatPercentDelta adds explicit sign and handles NaN`() {
        assertEquals("+14.5%", MetricFormatter.formatPercentDelta(14.5, locale = Locale.US))
        assertEquals("-6.2%", MetricFormatter.formatPercentDelta(-6.2, locale = Locale.US))
        assertEquals("N/A", MetricFormatter.formatPercentDelta(Double.NaN, locale = Locale.US))
    }
}

