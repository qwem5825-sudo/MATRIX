package com.matrix.calculator

import org.junit.Assert.*
import org.junit.Test

class EngineeringPhysicsTest {
    @Test fun solvesOhmsLawAndPower() {
        val r = EngineeringPhysics.ohmsLaw(voltage = 12.0, resistance = 6.0)
        assertEquals(2.0, r.current, 1e-12)
        assertEquals(24.0, EngineeringPhysics.electricalPower(r.voltage, r.current), 1e-12)
    }

    @Test fun computesParallelResistance() {
        assertEquals(2.0, EngineeringPhysics.parallelResistance(3.0, 6.0), 1e-12)
    }

    @Test fun computesMotionAndEnergy() {
        val motion = EngineeringPhysics.kinematics(2.0, 3.0, 4.0)
        assertEquals(32.0, motion.displacement, 1e-12)
        assertEquals(14.0, motion.finalVelocity, 1e-12)
        assertEquals(100.0, EngineeringPhysics.kineticEnergy(2.0, 10.0), 1e-12)
    }

    @Test fun computesGeometry() {
        assertEquals(2.0 * Math.PI, EngineeringPhysics.circle(1.0).first, 1e-12)
        assertEquals(Math.PI, EngineeringPhysics.circle(1.0).second, 1e-12)
        assertEquals(6.0, EngineeringPhysics.triangleArea(3.0, 4.0), 1e-12)
    }

    @Test fun computesCapacitorAndRcValues() {
        assertEquals(0.006, EngineeringPhysics.capacitorCharge(0.002, 3.0), 1e-12)
        assertEquals(0.009, EngineeringPhysics.capacitorEnergy(0.002, 3.0), 1e-12)
        assertEquals(0.003, EngineeringPhysics.capacitorsParallel(0.001, 0.002), 1e-12)
        assertEquals(0.0005, EngineeringPhysics.capacitorsSeries(0.001, 0.001), 1e-12)
        assertEquals(2.0, EngineeringPhysics.rcTimeConstant(1000.0, 0.002), 1e-12)
    }

    @Test fun rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            EngineeringPhysics.ohmsLaw(voltage = 10.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EngineeringPhysics.parallelResistance(2.0, 0.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            EngineeringPhysics.kinematics(0.0, 1.0, -1.0)
        }
    }
}
