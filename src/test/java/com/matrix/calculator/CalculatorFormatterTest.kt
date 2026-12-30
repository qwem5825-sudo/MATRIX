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

    @Test fun formatsVerySmallAndVeryLargeValuesInParserCompatibleScientificNotation() {
        assertEquals("1E-12", CalculatorFormatter.format(1e-12))
        assertEquals("1E12", CalculatorFormatter.format(1e12))
    }

    @Test fun scientificNotationRoundTripsThroughExpressionEngine() {
        assertEquals(1e-12, CalculatorEngine.evaluate(CalculatorFormatter.format(1e-12)), 1e-24)
        assertEquals(1e12, CalculatorEngine.evaluate(CalculatorFormatter.format(1e12)), 1e-2)
    }

    @Test fun normalizesNegativeZero() {
        assertEquals("0", CalculatorFormatter.format(-0.0))
    }

    @Test fun rejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) {
            CalculatorFormatter.format(Double.NaN)
        }
    }
}
