package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryRegisterTest {
    @Test fun supportsClearRecallAddAndSubtract() {
        val memory = MemoryRegister(5.0)
        memory.add(2.5)
        assertEquals(7.5, memory.value, 1e-12)
        memory.subtract(3.0)
        assertEquals(4.5, memory.value, 1e-12)
        memory.clear()
        assertEquals(0.0, memory.value, 1e-12)
    }

    @Test fun rejectsNonFiniteValues() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            MemoryRegister(Double.NaN)
        }
    }
}
