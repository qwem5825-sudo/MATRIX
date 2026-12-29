package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NumberBaseEngineTest {
    @Test fun convertsBetweenCommonAndArbitraryBases() {
        assertEquals("FF", NumberBaseEngine.convert("255", 10, 16))
        assertEquals("11111111", NumberBaseEngine.convert("FF", 16, 2))
        assertEquals("-10", NumberBaseEngine.convert("-A", 16, 10))
    }

    @Test fun boundsShiftAmounts() {
        assertThrows(IllegalArgumentException::class.java) {
            NumberBaseEngine.bitwise("1", "100", 10, "SHL", 8)
        }
    }

    @Test fun appliesEveryBitwiseOperationWithinConfiguredWidth() {
        assertEquals("8", NumberBaseEngine.bitwise("1", "3", 10, "SHL").toString(10))
        assertEquals("2", NumberBaseEngine.bitwise("5", "", 10, "NOT", 3).toString(10))
        assertEquals("8", NumberBaseEngine.bitwise("C", "A", 16, "AND").toString(16).uppercase())
        assertEquals("E", NumberBaseEngine.bitwise("C", "A", 16, "OR").toString(16).uppercase())
        assertEquals("6", NumberBaseEngine.bitwise("C", "A", 16, "XOR").toString(16).uppercase())
        assertEquals("F0", NumberBaseEngine.bitwise("0F", "0", 16, "NOT", 8).toString(16).uppercase())
        assertEquals("FE", NumberBaseEngine.bitwise("FF", "1", 16, "SHL", 8).toString(16).uppercase())
        assertEquals("7F", NumberBaseEngine.bitwise("FF", "1", 16, "SHR", 8).toString(16).uppercase())
    }

    @Test fun masksNegativeInputsToUnsignedWidth() {
        assertEquals("FF", NumberBaseEngine.bitwise("-1", "0", 10, "OR", 8).toString(16).uppercase())
    }

    @Test fun rejectsInvalidWidthsAndUnknownOperations() {
        assertThrows(IllegalArgumentException::class.java) {
            NumberBaseEngine.bitwise("1", "1", 10, "AND", 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            NumberBaseEngine.bitwise("1", "1", 10, "NAND")
        }
    }
}
