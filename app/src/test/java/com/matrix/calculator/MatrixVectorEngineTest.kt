package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MatrixVectorEngineTest {
    @Test fun parsesAndOperatesOnMatrices() {
        val a = NumericMatrix.parse("1,2;3,4")
        assertEquals(-2.0, a.determinant(), 1e-10)
        assertEquals(NumericMatrix(listOf(listOf(1.0,3.0),listOf(2.0,4.0))), a.transpose())
        val inverse = a.inverse()
        assertEquals(1.0, (a * inverse).rows[0][0], 1e-10)
        assertEquals(0.0, (a * inverse).rows[0][1], 1e-10)
    }

    @Test fun rejectsSingularAndIncompatibleMatrices() {
        assertThrows(IllegalArgumentException::class.java) {
            NumericMatrix.parse("1,2;2,4").inverse()
        }
        assertThrows(IllegalArgumentException::class.java) {
            NumericMatrix.parse("1,2") * NumericMatrix.parse("1,2")
        }
    }

    @Test fun addsAndSubtractsMatrices() {
        val a = NumericMatrix.parse("1,2;3,4")
        val b = NumericMatrix.parse("5,6;7,8")
        assertEquals(NumericMatrix.parse("6,8;10,12"), a + b)
        assertEquals(NumericMatrix.parse("-4,-4;-4,-4"), a - b)
    }

    @Test fun computesVectorProductsAndAngles() {
        assertEquals(32.0, VectorEngine.dot(listOf(1.0,2.0,3.0), listOf(4.0,5.0,6.0)), 1e-10)
        assertEquals(listOf(-3.0,6.0,-3.0), VectorEngine.cross(listOf(1.0,2.0,3.0), listOf(4.0,5.0,6.0)))
        assertEquals(90.0, VectorEngine.angleDegrees(listOf(1.0,0.0), listOf(0.0,1.0)), 1e-10)
    }
}
