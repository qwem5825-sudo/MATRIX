package com.matrix.calculator

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** Locale-stable finite-result formatting shared by the calculator and solver tools. */
object CalculatorFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val decimal = DecimalFormat("0.##########", symbols)
    private val scientific = DecimalFormat("0.##########E0", symbols)

    fun format(value: Double): String {
        require(value.isFinite()) { "Cannot format a non-finite result" }
        if (value == 0.0) return "0"
        if (abs(value) < 1e-8 || abs(value) >= 1e12) return scientific.format(value)
        rationalString(value)?.let { return it }
        return decimal.format(value)
    }

    private fun rationalString(value: Double): String? {
        for (denominator in 1L..10000L) {
            val scaled = value * denominator
            if (!scaled.isFinite() || scaled < Long.MIN_VALUE.toDouble() || scaled > Long.MAX_VALUE.toDouble()) continue
            val numerator = scaled.roundToLong()
            val candidate = numerator.toDouble() / denominator
            val tolerance = 1e-10 * maxOf(abs(value), 1e-12)
            if (abs(candidate - value) <= tolerance) {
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
