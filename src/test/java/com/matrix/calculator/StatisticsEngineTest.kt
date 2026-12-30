package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsEngineTest {
    @Test fun computesDescriptiveStatistics() {
        val s = StatisticsEngine.summarize(listOf(1.0,2.0,2.0,3.0))
        assertEquals(4, s.count)
        assertEquals(2.0, s.mean, 1e-10)
        assertEquals(2.0, s.median, 1e-10)
        assertEquals(listOf(2.0), s.modes)
        assertEquals(0.5, s.populationVariance, 1e-10)
        assertEquals(1.5, s.firstQuartile, 1e-10)
        assertEquals(2.5, s.thirdQuartile, 1e-10)
    }

    @Test fun rejectsEmptyAndNonFiniteData() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            StatisticsEngine.summarize(emptyList())
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            StatisticsEngine.parseList("1,NaN,3")
        }
    }

    @Test fun computesRegressionAndCombinatorics() {
        val r = StatisticsEngine.regression(listOf(1.0,2.0,3.0), listOf(3.0,5.0,7.0))
        assertEquals(2.0, r.slope, 1e-10)
        assertEquals(1.0, r.intercept, 1e-10)
        assertEquals(1.0, r.rSquared, 1e-10)
        assertEquals("10", StatisticsEngine.combinations(5,2).toString())
        assertEquals("60", StatisticsEngine.permutations(5,3).toString())
        assertTrue(StatisticsEngine.binomialProbability(4,2,0.5) > 0.37)
        assertEquals(0.6875, StatisticsEngine.binomialCdf(4,2,0.5), 1e-10)
        assertEquals(1.0, StatisticsEngine.binomialCdf(10,10,0.3), 1e-12)
        assertEquals(0.0, StatisticsEngine.binomialCdf(10,0,1.0), 1e-12)
        assertEquals(Math.exp(-2.0) * 2.0, StatisticsEngine.poissonProbability(2.0,1), 1e-10)
        assertEquals(0.5, StatisticsEngine.normalCdf(0.0), 1e-7)
        assertEquals(1.0 / kotlin.math.sqrt(2.0 * Math.PI), StatisticsEngine.normalPdf(0.0), 1e-10)
    }
}
