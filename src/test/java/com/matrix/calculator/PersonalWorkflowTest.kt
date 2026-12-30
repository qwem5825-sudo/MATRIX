package com.matrix.calculator

import org.junit.Assert.*
import org.junit.Test

class PersonalWorkflowTest {
    @Test fun normalizesNamedRegisters() {
        assertEquals("Travel Budget", PersonalWorkflow.normalizeRegisterName("  Travel   Budget "))
    }

    @Test fun rejectsBlankOrLongRegisterNames() {
        assertThrows(IllegalArgumentException::class.java) { PersonalWorkflow.normalizeRegisterName("  ") }
        assertThrows(IllegalArgumentException::class.java) {
            PersonalWorkflow.normalizeRegisterName("A".repeat(25))
        }
    }

    @Test fun rejectsNonFiniteRegisterValues() {
        assertThrows(IllegalArgumentException::class.java) {
            PersonalWorkflow.validateRegisterValue(Double.NaN)
        }
    }
}
