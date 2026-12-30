package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorFormatterTest {
    @Test fun formatsIntegersAndReducedSimpleFractions() {
        assertEquals("2", CalculatorFormatter.format(2.0))
        assertEquals("1/2", CalculatorFormatter.format(0.5))
        assertEquals("1 1/2", CalculatorFormatter.format(1.5))
        assertEquals("-1 1/2", CalculatorFormatter.format(-1.5))
    }

    @Test fun keepsNonRationalDecimalsReadable() {
        assertEquals("1.4142135624", CalculatorFormatter.format(kotlin.math.sqrt(2.0)))
    }

    @Test fun rejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorFormatter.format(Double.NaN)
        }
    }
}
