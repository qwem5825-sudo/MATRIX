package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class DataTableEngineTest {
    @Test fun rejectsOversizedTablesAndWrongDirectionSteps() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            DataTableEngine.generate("x", 0.0, 1000000.0, 0.0001)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            DataTableEngine.generate("x", 0.0, 10.0, -1.0)
        }
    }

    @Test fun rejectsNonFiniteRangesAndEmptyExpressions() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            DataTableEngine.generate("", 0.0, 1.0, 0.1)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            DataTableEngine.generate("x", Double.NaN, 1.0, 0.1)
        }
    }

    @Test fun generatesExpressionTablesAndCsv() {
        val rows = DataTableEngine.generate("x^2", -1.0, 1.0, 1.0)
        assertEquals(listOf(1.0,0.0,1.0), rows.map { it.y })
        assertEquals("x,y\r\n-1.0,1.0\r\n0.0,0.0\r\n1.0,1.0\r\n", DataTableEngine.toCsv(rows))
    }
}
