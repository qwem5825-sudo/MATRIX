package com.matrix.calculator

import kotlin.math.sqrt

/** Descriptive statistics, least-squares regression and discrete probability helpers. */
object StatisticsEngine {
    data class Summary(
        val count: Int, val sum: Double, val mean: Double, val median: Double,
        val minimum: Double, val maximum: Double, val populationVariance: Double,
        val sampleVariance: Double, val populationStdDev: Double, val sampleStdDev: Double,
        val modes: List<Double>
    )

    data class Regression(val slope: Double, val intercept: Double, val correlation: Double, val rSquared: Double)

    fun parseList(source: String): List<Double> {
        val values = source.trim().split(Regex("[,;\\s]+")).filter { it.isNotBlank() }.map { it.toDouble() }
        require(values.isNotEmpty() && values.all { it.isFinite() }) { "Enter a non-empty list of finite numbers" }
        return values
    }

    fun summarize(values: List<Double>): Summary {
        require(values.isNotEmpty() && values.all { it.isFinite() }) { "Data must contain finite values" }
        val sorted = values.sorted()
        val mean = values.average()
        val popVariance = values.sumOf { (it - mean) * (it - mean) } / values.size
        val counts = values.groupingBy { it }.eachCount()
        val maxCount = counts.values.maxOrNull()!!
        return Summary(
            values.size, values.sum(), mean,
            if (sorted.size % 2 == 1) sorted[sorted.size / 2]
            else (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0,
            sorted.first(), sorted.last(), popVariance,
            if (values.size > 1) popVariance * values.size / (values.size - 1) else Double.NaN,
            sqrt(popVariance),
            if (values.size > 1) sqrt(popVariance * values.size / (values.size - 1)) else Double.NaN,
            if (maxCount <= 1) emptyList() else counts.filterValues { it == maxCount }.keys.sorted()
        )
    }

    fun regression(x: List<Double>, y: List<Double>): Regression {
        require(x.size == y.size && x.size >= 2) { "Regression needs at least two paired points" }
        require((x + y).all { it.isFinite() }) { "Data must be finite" }
        val mx = x.average(); val my = y.average()
        val xx = x.sumOf { (it - mx) * (it - mx) }
        val yy = y.sumOf { (it - my) * (it - my) }
        require(xx > 0.0 && yy > 0.0) { "Regression requires variation in both variables" }
        val xy = x.indices.sumOf { (x[it] - mx) * (y[it] - my) }
        val slope = xy / xx
        val correlation = xy / sqrt(xx * yy)
        return Regression(slope, my - slope * mx, correlation, correlation * correlation)
    }

    fun factorial(n: Int): java.math.BigInteger {
        require(n in 0..10000) { "n must be between 0 and 10000" }
        var result = java.math.BigInteger.ONE
        for (i in 2..n) result = result.multiply(java.math.BigInteger.valueOf(i.toLong()))
        return result
    }

    fun combinations(n: Int, r: Int): java.math.BigInteger {
        require(n >= 0 && r in 0..n) { "Require 0 ≤ r ≤ n" }
        val k = minOf(r, n - r)
        var result = java.math.BigInteger.ONE
        for (i in 1..k) result = result.multiply(java.math.BigInteger.valueOf((n - k + i).toLong()))
            .divide(java.math.BigInteger.valueOf(i.toLong()))
        return result
    }

    fun permutations(n: Int, r: Int): java.math.BigInteger {
        require(n >= 0 && r in 0..n) { "Require 0 ≤ r ≤ n" }
        var result = java.math.BigInteger.ONE
        for (i in 0 until r) result = result.multiply(java.math.BigInteger.valueOf((n - i).toLong()))
        return result
    }

    fun binomialProbability(n: Int, k: Int, p: Double): Double {
        require(n in 0..10000 && k in 0..n && p.isFinite() && p in 0.0..1.0) { "Invalid binomial parameters" }
        val coefficient = combinations(n, k).toDouble()
        return coefficient * p.powInt(k) * (1.0 - p).powInt(n - k)
    }

    private fun Double.powInt(power: Int): Double {
        var result = 1.0
        repeat(power) { result *= this }
        return result
    }
}
