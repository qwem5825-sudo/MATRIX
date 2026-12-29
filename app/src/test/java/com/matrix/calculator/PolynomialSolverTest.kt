package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class PolynomialSolverTest {
    @Test fun findsDistinctRealRootsOfCubic() {
        val roots = PolynomialSolver.realRoots(listOf(1.0, -6.0, 11.0, -6.0))
        assertEquals(3, roots.size)
        assertEquals(1.0, roots[0], 1e-6)
        assertEquals(2.0, roots[1], 1e-6)
        assertEquals(3.0, roots[2], 1e-6)
    }

    @Test fun detectsRepeatedRootsAtCriticalPoints() {
        val roots = PolynomialSolver.realRoots(listOf(1.0, -2.0, 1.0))
        assertEquals(1, roots.size)
        assertEquals(1.0, roots[0], 1e-6)
    }

    @Test fun returnsNoRealRootsForPositiveQuadratic() {
        assertEquals(emptyList<Double>(), PolynomialSolver.realRoots(listOf(1.0, 0.0, 1.0)))
    }
}
