package com.matrix.calculator

import org.junit.Assert.*
import org.junit.Test

class ProfessionalToolsTest {
    @Test fun simpleInterestAndLoanPayment() {
        val simple = ProfessionalTools.simpleInterest(1000.0, 5.0, 2.0)
        assertEquals(100.0, simple.interest, 1e-9)
        assertEquals(1100.0, simple.total, 1e-9)
        assertEquals(100.0, ProfessionalTools.monthlyLoanPayment(1200.0, 0.0, 12), 1e-9)
    }

    @Test fun compoundAmount() {
        assertEquals(1210.0, ProfessionalTools.compoundAmount(1000.0, 10.0, 1, 2.0), 1e-8)
    }

    @Test fun datesAreStrictAndCanBeShifted() {
        assertEquals(2L, ProfessionalTools.daysBetween("2024-02-28", "2024-03-01"))
        assertEquals("2024-03-01", ProfessionalTools.addDays("2024-02-28", 2))
        assertThrows(IllegalArgumentException::class.java) {
            ProfessionalTools.daysBetween("2024-02-30", "2024-03-01")
        }
    }

    @Test fun unitConversionsIncludeTemperature() {
        assertEquals(1000.0, ProfessionalTools.convertUnit(1.0, "Length", "km", "m"), 1e-9)
        assertEquals(32.0, ProfessionalTools.convertUnit(0.0, "Temperature", "°C", "°F"), 1e-9)
        assertEquals(273.15, ProfessionalTools.convertUnit(0.0, "Temperature", "°C", "K"), 1e-9)
    }

    @Test fun significantFiguresRoundCorrectly() {
        assertEquals("1.23", ProfessionalTools.roundSignificant("1.2345", 3))
        assertEquals("12.3E+3", ProfessionalTools.roundSignificant("12345", 3))
        assertEquals("0", ProfessionalTools.roundSignificant("0", 5))
    }

    @Test fun rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) { ProfessionalTools.simpleInterest(-1.0, 5.0, 1.0) }
        assertThrows(IllegalArgumentException::class.java) { ProfessionalTools.convertUnit(1.0, "Length", "kg", "m") }
        assertThrows(IllegalArgumentException::class.java) { ProfessionalTools.monthlyLoanPayment(1000.0, -1.0, 12) }
    }
}
