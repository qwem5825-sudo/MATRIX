package com.matrix.calculator

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Offline engineering and introductory physics calculators. SI units are used throughout. */
object EngineeringPhysics {
    data class OhmsResult(val voltage: Double, val current: Double, val resistance: Double)
    data class MotionResult(val displacement: Double, val finalVelocity: Double)

    private fun finite(vararg values: Double) {
        require(values.all { it.isFinite() }) { "All inputs must be finite numbers" }
    }
    private fun result(value: Double): Double {
        require(value.isFinite()) { "Result is outside the supported numeric range" }
        return value
    }

    /** Exactly two of voltage (V), current (A), resistance (Ω) must be supplied. */
    fun ohmsLaw(voltage: Double? = null, current: Double? = null, resistance: Double? = null): OhmsResult {
        val supplied = listOf(voltage, current, resistance).count { it != null }
        require(supplied == 2) { "Enter exactly two of voltage, current and resistance" }
        listOfNotNull(voltage, current, resistance).forEach { finite(it) }
        val v: Double
        val i: Double
        val r: Double
        when {
            voltage == null -> {
                i = current!!; r = resistance!!
                require(r != 0.0) { "Resistance cannot be zero" }
                v = i * r
            }
            current == null -> {
                v = voltage; r = resistance!!
                require(r != 0.0) { "Resistance cannot be zero" }
                i = v / r
            }
            else -> {
                v = voltage; i = current
                require(i != 0.0) { "Current cannot be zero when solving resistance" }
                r = v / i
            }
        }
        return OhmsResult(result(v), result(i), result(r))
    }

    fun electricalPower(voltage: Double, current: Double): Double {
        finite(voltage, current)
        return result(voltage * current)
    }

    fun parallelResistance(vararg resistances: Double): Double {
        require(resistances.size >= 2) { "Enter at least two resistors" }
        finite(*resistances)
        require(resistances.all { it > 0.0 }) { "Every resistance must be positive" }
        return result(1.0 / resistances.sumOf { 1.0 / it })
    }

    /** Constant-acceleration motion: s = ut + 1/2 at² and v = u + at. */
    fun kinematics(initialVelocity: Double, acceleration: Double, time: Double): MotionResult {
        finite(initialVelocity, acceleration, time)
        require(time >= 0.0) { "Time cannot be negative" }
        val displacement = initialVelocity * time + 0.5 * acceleration * time.pow(2)
        val finalVelocity = initialVelocity + acceleration * time
        return MotionResult(result(displacement), result(finalVelocity))
    }

    fun force(massKg: Double, accelerationMps2: Double): Double {
        finite(massKg, accelerationMps2)
        require(massKg >= 0.0) { "Mass cannot be negative" }
        return result(massKg * accelerationMps2)
    }

    fun work(forceN: Double, distanceM: Double, angleDegrees: Double = 0.0): Double {
        finite(forceN, distanceM, angleDegrees)
        require(distanceM >= 0.0) { "Distance cannot be negative" }
        return result(forceN * distanceM * cos(Math.toRadians(angleDegrees)))
    }

    fun kineticEnergy(massKg: Double, velocityMps: Double): Double {
        finite(massKg, velocityMps)
        require(massKg >= 0.0) { "Mass cannot be negative" }
        return result(0.5 * massKg * velocityMps.pow(2))
    }

    fun potentialEnergy(massKg: Double, heightM: Double, gravity: Double = 9.80665): Double {
        finite(massKg, heightM, gravity)
        require(massKg >= 0.0 && gravity >= 0.0) { "Mass and gravity cannot be negative" }
        return result(massKg * gravity * heightM)
    }

    fun circle(radius: Double): Pair<Double, Double> {
        finite(radius); require(radius >= 0.0) { "Radius cannot be negative" }
        return result(2.0 * PI * radius) to result(PI * radius.pow(2))
    }

    fun sphere(radius: Double): Pair<Double, Double> {
        finite(radius); require(radius >= 0.0) { "Radius cannot be negative" }
        return result(4.0 * PI * radius.pow(2)) to result(4.0 / 3.0 * PI * radius.pow(3))
    }

    fun cylinder(radius: Double, height: Double): Pair<Double, Double> {
        finite(radius, height)
        require(radius >= 0.0 && height >= 0.0) { "Radius and height cannot be negative" }
        val surfaceArea = 2.0 * PI * radius * (radius + height)
        val volume = PI * radius.pow(2) * height
        return result(surfaceArea) to result(volume)
    }

    fun triangleArea(base: Double, height: Double): Double {
        finite(base, height)
        require(base >= 0.0 && height >= 0.0) { "Base and height cannot be negative" }
        return result(0.5 * base * height)
    }

    /** Capacitance is in farads, voltage in volts, charge in coulombs and energy in joules. */
    fun capacitorCharge(capacitanceF: Double, voltageV: Double): Double {
        finite(capacitanceF, voltageV)
        require(capacitanceF >= 0.0) { "Capacitance cannot be negative" }
        return result(capacitanceF * voltageV)
    }

    fun capacitorEnergy(capacitanceF: Double, voltageV: Double): Double {
        finite(capacitanceF, voltageV)
        require(capacitanceF >= 0.0) { "Capacitance cannot be negative" }
        return result(0.5 * capacitanceF * voltageV.pow(2))
    }

    fun capacitorsParallel(vararg capacitancesF: Double): Double {
        require(capacitancesF.size >= 2) { "Enter at least two capacitors" }
        finite(*capacitancesF)
        require(capacitancesF.all { it > 0.0 }) { "Every capacitance must be positive" }
        return result(capacitancesF.sum())
    }

    fun capacitorsSeries(vararg capacitancesF: Double): Double {
        require(capacitancesF.size >= 2) { "Enter at least two capacitors" }
        finite(*capacitancesF)
        require(capacitancesF.all { it > 0.0 }) { "Every capacitance must be positive" }
        return result(1.0 / capacitancesF.sumOf { 1.0 / it })
    }

    fun rcTimeConstant(resistanceOhm: Double, capacitanceF: Double): Double {
        finite(resistanceOhm, capacitanceF)
        require(resistanceOhm >= 0.0 && capacitanceF >= 0.0) { "Resistance and capacitance cannot be negative" }
        return result(resistanceOhm * capacitanceF)
    }
}
