package com.matrix.calculator

import kotlin.math.atan2
import kotlin.math.hypot

/** Finite complex arithmetic with explicit division-by-zero handling. */
data class ComplexNumber(val real: Double, val imaginary: Double = 0.0) {
    init { require(real.isFinite() && imaginary.isFinite()) { "Complex components must be finite" } }

    operator fun plus(other: ComplexNumber) = ComplexNumber(real + other.real, imaginary + other.imaginary)
    operator fun minus(other: ComplexNumber) = ComplexNumber(real - other.real, imaginary - other.imaginary)
    operator fun times(other: ComplexNumber) = ComplexNumber(
        real * other.real - imaginary * other.imaginary,
        real * other.imaginary + imaginary * other.real
    )
    operator fun div(other: ComplexNumber): ComplexNumber {
        val scale = other.real * other.real + other.imaginary * other.imaginary
        require(scale > 0.0 && scale.isFinite()) { "Cannot divide by zero complex number" }
        return ComplexNumber(
            (real * other.real + imaginary * other.imaginary) / scale,
            (imaginary * other.real - real * other.imaginary) / scale
        )
    }

    fun conjugate() = ComplexNumber(real, -imaginary)
    fun magnitude() = hypot(real, imaginary)
    fun argumentRadians() = atan2(imaginary, real)

    fun pow(exponent: Int): ComplexNumber {
        require(kotlin.math.abs(exponent) <= 10000) { "Integer power is too large" }
        if (exponent == 0) return ComplexNumber(1.0)
        var base = if (exponent < 0) ComplexNumber(1.0) / this else this
        var power = kotlin.math.abs(exponent)
        var result = ComplexNumber(1.0)
        while (power > 0) {
            if (power and 1 == 1) result *= base
            power = power ushr 1
            if (power > 0) base *= base
        }
        return result
    }

    override fun toString(): String {
        val sign = if (imaginary < 0) " - " else " + "
        val imag = kotlin.math.abs(imaginary)
        return if (imaginary == 0.0) real.toString()
        else if (real == 0.0) "${imaginary}i"
        else "${real}$sign${imag}i"
    }
}
