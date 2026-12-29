package com.matrix.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionDisplayTest {
    @Test fun rendersScientificSymbolsForLcdPreview() {
        assertEquals("√(9) + π × 2", ExpressionDisplay.pretty("sqrt(9) + pi * 2"))
    }

    @Test fun leavesEditableSourceSemanticsIntact() {
        assertEquals("x^2/3", ExpressionDisplay.pretty("x^2/3"))
    }
}
