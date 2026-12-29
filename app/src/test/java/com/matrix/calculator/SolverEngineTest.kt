package com.matrix.calculator

import org.junit.Assert.*
import org.junit.Test

class SolverEngineTest {
    @Test fun solvesLinearEquationAndDegenerateCases() {
        assertEquals(2.0, (SolverEngine.solveLinear(3.0, -6.0) as SolverEngine.LinearSolution.Unique).x, 1e-10)
        assertSame(SolverEngine.LinearSolution.NoSolution, SolverEngine.solveLinear(0.0, 4.0))
        assertSame(SolverEngine.LinearSolution.InfiniteSolutions, SolverEngine.solveLinear(0.0, 0.0))
    }

    @Test fun solvesQuadraticsWithRealRepeatedAndComplexRoots() {
        val two = SolverEngine.solveQuadratic(1.0, -3.0, 2.0) as SolverEngine.QuadraticSolution.TwoReal
        assertEquals(1.0, two.first, 1e-10)
        assertEquals(2.0, two.second, 1e-10)
        val repeated = SolverEngine.solveQuadratic(1.0, 2.0, 1.0) as SolverEngine.QuadraticSolution.OneReal
        assertEquals(-1.0, repeated.value, 1e-10)
        val complex = SolverEngine.solveQuadratic(1.0, 0.0, 1.0) as SolverEngine.QuadraticSolution.TwoComplex
        assertEquals(1.0, complex.imaginaryMagnitude, 1e-10)
    }

    @Test fun reducesQuadraticToLinearWhenLeadingCoefficientIsZero() {
        val result = SolverEngine.solveQuadratic(0.0, 2.0, -8.0) as SolverEngine.QuadraticSolution.OneReal
        assertEquals(4.0, result.value, 1e-10)
    }

    @Test fun solvesTwoByTwoLinearSystems() {
        val result = SolverEngine.solveSystem2x2(2.0, 1.0, 5.0, 1.0, -1.0, 1.0)!!
        assertEquals(2.0, result.x, 1e-10)
        assertEquals(1.0, result.y, 1e-10)
        assertNull(SolverEngine.solveSystem2x2(1.0, 2.0, 3.0, 2.0, 4.0, 6.0))
    }

    @Test fun solvesStrictAndInclusiveLinearInequalities() {
        val less = SolverEngine.solveLinearInequality(2.0, -4.0, "<")!!
        assertTrue(less.contains(1.0))
        assertFalse(less.contains(2.0))
        val greater = SolverEngine.solveLinearInequality(-1.0, 3.0, ">=")!!
        assertTrue(greater.contains(3.0))
        assertTrue(greater.contains(2.0))
        assertFalse(greater.contains(4.0))
        assertNull(SolverEngine.solveLinearInequality(0.0, 1.0, "<"))
    }

    @Test fun bisectsBracketedRootsAndRejectsInvalidBrackets() {
        val root = SolverEngine.bisect(0.0, 2.0) { it * it - 2.0 }
        assertEquals(kotlin.math.sqrt(2.0), root.value, 1e-8)
        assertTrue(root.iterations > 0)
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            SolverEngine.bisect(2.0, 3.0) { it * it + 1.0 }
        }
    }

    @Test fun rejectsSolutionsOutsideFloatingPointRange() {
        org.junit.Assert.assertThrows(ArithmeticException::class.java) {
            SolverEngine.solveLinear(1e-320, 1.0, epsilon = 1e-323)
        }
    }

    @Test fun bisectsAcrossLargeFiniteBracketsWithoutMidpointOverflow() {
        val root = SolverEngine.bisect(-1e308, 1e308, tolerance = 1e290) { it / 1e308 }
        assertEquals(0.0, root.value, 1e290)
    }

    @Test fun rejectsNonFiniteSolverInputs() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            SolverEngine.solveLinear(Double.NaN, 1.0)
        }
    }
}
