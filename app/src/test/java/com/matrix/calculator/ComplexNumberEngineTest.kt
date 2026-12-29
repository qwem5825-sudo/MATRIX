package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ComplexNumberEngineTest {
    @Test fun supportsComplexArithmeticAndConjugates() {
        val a = ComplexNumber(2.0, 3.0)
        val b = ComplexNumber(1.0, -4.0)
        assertEquals(ComplexNumber(3.0, -1.0), a + b)
        assertEquals(ComplexNumber(14.0, -5.0), a * b)
        assertEquals(ComplexNumber(2.0, -3.0), a.conjugate())
        assertEquals(kotlin.math.sqrt(13.0), a.magnitude(), 1e-10)
    }

    @Test fun supportsIntegerPowersAndDivision() {
        assertEquals(ComplexNumber(-5.0, 12.0), ComplexNumber(2.0, 3.0).pow(2))
        assertEquals(ComplexNumber(0.5, 0.0), ComplexNumber(2.0).pow(-1))
        assertThrows(IllegalArgumentException::class.java) {
            ComplexNumber(1.0) / ComplexNumber(0.0)
        }
    }

    @Test fun rejectsIntMinimumExponentInsteadOfOverflowingAbsoluteValue() {
        assertThrows(IllegalArgumentException::class.java) {
            ComplexNumber(1.0).pow(Int.MIN_VALUE)
        }
    }
}
