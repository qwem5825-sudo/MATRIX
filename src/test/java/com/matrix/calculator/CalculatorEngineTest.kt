package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CalculatorEngineTest {
    @Test fun followsOperatorPrecedence() {
        assertEquals(14.0, CalculatorEngine.evaluate("2+3*4"), 1e-10)
    }

    @Test fun supportsNestedParenthesesAndRightAssociativePowers() {
        assertEquals(512.0, CalculatorEngine.evaluate("2^3^2"), 1e-10)
        assertEquals(64.0, CalculatorEngine.evaluate("(2+2)^3"), 1e-10)
    }

    @Test fun appliesUnaryMinusAfterExponentiation() {
        assertEquals(-4.0, CalculatorEngine.evaluate("-2^2"), 1e-10)
        assertEquals(0.25, CalculatorEngine.evaluate("2^-2"), 1e-10)
    }

    @Test fun supportsDegreeAndRadianModes() {
        assertEquals(1.0, CalculatorEngine.evaluate("sin(90)", CalculatorEngine.AngleMode.DEG), 1e-10)
        assertEquals(0.0, CalculatorEngine.evaluate("sin(0)", CalculatorEngine.AngleMode.RAD), 1e-10)
    }

    @Test fun supportsScientificFunctionsAndConstants() {
        assertEquals(2.0, CalculatorEngine.evaluate("log(100)"), 1e-10)
        assertEquals(2.0, CalculatorEngine.evaluate("sqrt(4)"), 1e-10)
        assertEquals(Math.PI, CalculatorEngine.evaluate("pi"), 1e-10)
    }

    @Test fun evaluatesSimpleAndMixedFractions() {
        assertEquals(0.5, CalculatorEngine.evaluate("1/2"), 1e-10)
        assertEquals(1.5, CalculatorEngine.evaluate("1 1/2"), 1e-10)
        assertEquals(11.0, CalculatorEngine.evaluate("2 3/4*4"), 1e-10)
        assertEquals(-1.5, CalculatorEngine.evaluate("-1 1/2"), 1e-10)
    }

    @Test fun rejectsDivisionByZero() {
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("5/0") }
    }

    @Test fun rejectsTrailingGarbage() {
        assertThrows(IllegalArgumentException::class.java) { CalculatorEngine.evaluate("2+2abc") }
    }

    @Test fun rejectsUndefinedScientificResults() {
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("sqrt(-1)") }
        assertThrows(ArithmeticException::class.java) { CalculatorEngine.evaluate("ln(0)") }
    }

    @Test fun supportsInverseTrigonometricFunctionsInBothAngleModes() {
        assertEquals(30.0, CalculatorEngine.evaluate("asin(0.5)", CalculatorEngine.AngleMode.DEG), 1e-10)
        assertEquals(Math.PI / 2.0, CalculatorEngine.evaluate("asin(1)", CalculatorEngine.AngleMode.RAD), 1e-10)
    }

    @Test fun evaluatesExpressionsWithSubstitutedVariables() {
        assertEquals(15.0, CalculatorEngine.evaluate("x^2+2*x", variables = mapOf("x" to 3.0)), 1e-10)
    }

    @Test fun supportsCubeRootsIncludingNegativeValues() {
        assertEquals(3.0, CalculatorEngine.evaluate("cbrt(27)"), 1e-10)
        assertEquals(-2.0, CalculatorEngine.evaluate("cbrt(-8)"), 1e-10)
    }

    @Test fun parsesScientificNotation() {
        assertEquals(1000.0, CalculatorEngine.evaluate("1e3"), 1e-10)
        assertEquals(0.0125, CalculatorEngine.evaluate("1.25E-2"), 1e-10)
    }

    @Test fun supportsNestedScientificExpressions() {
        assertEquals(3.0, CalculatorEngine.evaluate("sqrt(9)+log(100)-2"), 1e-10)
    }
}
