package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculusEngineTest {
    @Test fun estimatesDerivativeWithCentralDifference() {
        assertEquals(6.0, CalculusEngine.derivative("x^2", 3.0), 1e-5)
    }

    @Test fun estimatesTwoSidedLimit() {
        assertEquals(2.0, CalculusEngine.limit("(x^2-1)/(x-1)", 1.0), 1e-5)
    }

    @Test fun rejectsDisagreeingTwoSidedLimits() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            CalculusEngine.limit("1/x", 0.0)
        }
    }

    @Test fun rejectsSymmetricDivergentTwoSidedLimits() {
        org.junit.Assert.assertThrows(ArithmeticException::class.java) {
            CalculusEngine.limit("1/(x^2)", 0.0)
        }
    }

    @Test fun rejectsNonConvergentIntegrationInsteadOfReturningUnqualifiedApproximation() {
        org.junit.Assert.assertThrows(ArithmeticException::class.java) {
            CalculusEngine.integrate("x^4", 0.0, 1.0, tolerance = 1e-30, maxIntervals = 64)
        }
    }

    @Test fun rejectsDerivativeStepsOutsideFloatingPointRange() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            CalculusEngine.derivative("x", 1e308, step = 1e308)
        }
    }

    @Test fun integratesWithAdaptiveSimpsonRefinement() {
        assertEquals(9.0, CalculusEngine.integrate("x^2", 0.0, 3.0), 1e-6)
        assertEquals(-9.0, CalculusEngine.integrate("x^2", 3.0, 0.0), 1e-6)
    }
}
