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

    @Test fun rendersSimpleFractionsWithFractionSlash() {
        assertEquals("1⁄2 + 2 3⁄4", ExpressionDisplay.pretty("1/2 + 2 3/4"))
    }

    @Test fun rendersDecimalFractionsWithoutLosingDigits() {
        assertEquals("1.5⁄2.5", ExpressionDisplay.pretty("1.5/2.5"))
    }

    @Test fun rendersEnteredFractionTemplateAsStackedFractionToken() {
        assertEquals("3⁄4", ExpressionDisplay.pretty("(3)/(4)"))
    }

    @Test fun replacesPiOnlyAsACompleteToken() {
        assertEquals("π + spin + π", ExpressionDisplay.pretty("pi + spin + PI"))
    }

    @Test fun preservesComplexExponentTemplates() {
        assertEquals("x^(n+1)", ExpressionDisplay.pretty("x^(n+1)"))
    }
}
