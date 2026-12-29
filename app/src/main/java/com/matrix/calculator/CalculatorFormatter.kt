package com.matrix.calculator

import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.roundToLong

/** Consistent finite-result formatting shared by the calculator and solver tools. */
object CalculatorFormatter {
    private val decimal = DecimalFormat("0.##########")

    fun format(value: Double): String {
        require(value.isFinite()) { "Cannot format a non-finite result" }
        if (abs(value) < 1e12) rationalString(value)?.let { return it }
        return decimal.format(value)
    }

    private fun rationalString(value: Double): String? {
        for (denominator in 1L..10000L) {
            val numerator = (value * denominator).roundToLong()
            val candidate = numerator.toDouble() / denominator
            if (abs(candidate - value) <= 1e-10 * maxOf(1.0, abs(value))) {
                if (denominator == 1L) return numerator.toString()
                val sign = if (numerator < 0L) "-" else ""
                val magnitude = kotlin.math.abs(numerator)
                val whole = magnitude / denominator
                val remainder = magnitude % denominator
                return when {
                    whole == 0L -> "$sign$remainder/$denominator"
                    remainder == 0L -> "$sign$whole"
                    else -> "$sign$whole $remainder/$denominator"
                }
            }
        }
        return null
    }
}
