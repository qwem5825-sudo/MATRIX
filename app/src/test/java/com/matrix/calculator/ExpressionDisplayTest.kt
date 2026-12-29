package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionDisplayTest {
    @Test fun replacesCalculatorSymbolsForLcdPreview() {
        assertEquals("√(9) + π × 2 ÷ 4 − 1", ExpressionDisplay.pretty("sqrt(9) + pi * 2 / 4 - 1"))
    }

    @Test fun rendersSimpleExponentsAsSuperscript() {
        assertEquals("x²", ExpressionDisplay.pretty("x^(2)"))
        assertEquals("x⁻²", ExpressionDisplay.pretty("x^(-2)"))
    }

    @Test fun preservesComplexExponentTemplates() {
        assertEquals("x^(n+1)", ExpressionDisplay.pretty("x^(n+1)"))
    }
}
