package com.matrix.calculator

import kotlin.math.sqrt

/** Descriptive statistics, least-squares regression and discrete probability helpers. */
object StatisticsEngine {
    data class Summary(
        val count: Int, val sum: Double, val mean: Double, val median: Double,
        val minimum: Double, val maximum: Double, val firstQuartile: Double, val thirdQuartile: Double,
        val populationVariance: Double, val sampleVariance: Double,
        val populationStdDev: Double, val sampleStdDev: Double, val modes: List<Double>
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
            sorted.first(), sorted.last(), medianOf(sorted.take(sorted.size / 2)),
            medianOf(sorted.drop((sorted.size + 1) / 2)), popVariance,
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
        if (p == 0.0) return if (k == 0) 1.0 else 0.0
        if (p == 1.0) return if (k == n) 1.0 else 0.0
        return kotlin.math.exp(logCombination(n, k) + k * kotlin.math.ln(p) + (n - k) * kotlin.math.ln1p(-p))
    }

    fun binomialCdf(n: Int, k: Int, p: Double): Double {
        require(n in 0..10000 && k in 0..n && p.isFinite() && p in 0.0..1.0) { "Invalid binomial CDF parameters" }
        if (p == 0.0) return 1.0
        if (p == 1.0) return if (k == n) 1.0 else 0.0
        if (k == n) return 1.0
        if (k < n / 2) {
            var term = kotlin.math.exp(n * kotlin.math.ln1p(-p))
            var sum = term
            for (i in 0 until k) {
                term *= (n - i).toDouble() / (i + 1) * p / (1.0 - p)
                sum += term
            }
            return sum.coerceIn(0.0, 1.0)
        }
        var term = kotlin.math.exp(n * kotlin.math.ln(p))
        var upperTail = 0.0
        for (i in n downTo k + 1) {
            upperTail += term
            if (i > 0) term *= i.toDouble() / (n - i + 1) * (1.0 - p) / p
        }
        return (1.0 - upperTail).coerceIn(0.0, 1.0)
    }

    fun poissonProbability(lambda: Double, k: Int): Double {
        require(lambda.isFinite() && lambda >= 0.0 && k in 0..10000) { "Invalid Poisson parameters" }
        if (lambda == 0.0) return if (k == 0) 1.0 else 0.0
        return kotlin.math.exp(-lambda + k * kotlin.math.ln(lambda) - logFactorial(k))
    }

    fun normalPdf(x: Double, mean: Double = 0.0, standardDeviation: Double = 1.0): Double {
        require(x.isFinite() && mean.isFinite() && standardDeviation.isFinite() && standardDeviation > 0.0) { "Invalid normal parameters" }
        val z = (x - mean) / standardDeviation
        return kotlin.math.exp(-0.5 * z * z) / (standardDeviation * kotlin.math.sqrt(2.0 * Math.PI))
    }

    /** Abramowitz-Stegun approximation; absolute error is below about 8e-8. */
    fun normalCdf(x: Double, mean: Double = 0.0, standardDeviation: Double = 1.0): Double {
        require(x.isFinite() && mean.isFinite() && standardDeviation.isFinite() && standardDeviation > 0.0) { "Invalid normal parameters" }
        val z = (x - mean) / standardDeviation
        val sign = if (z < 0.0) -1.0 else 1.0
        val a = kotlin.math.abs(z) / kotlin.math.sqrt(2.0)
        val t = 1.0 / (1.0 + 0.3275911 * a)
        val erf = 1.0 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592) * t * kotlin.math.exp(-a * a)
        return (0.5 * (1.0 + sign * erf)).coerceIn(0.0, 1.0)
    }

    private fun medianOf(values: List<Double>): Double {
        if (values.isEmpty()) return Double.NaN
        val middle = values.size / 2
        return if (values.size % 2 == 1) values[middle] else (values[middle - 1] + values[middle]) / 2.0
    }

    private fun logCombination(n: Int, r: Int): Double {
        val k = minOf(r, n - r)
        var sum = 0.0
        for (i in 1..k) sum += kotlin.math.ln((n - k + i).toDouble()) - kotlin.math.ln(i.toDouble())
        return sum
    }

    private fun logFactorial(n: Int): Double {
        var sum = 0.0
        for (i in 2..n) sum += kotlin.math.ln(i.toDouble())
        return sum
    }

    private fun Double.powInt(power: Int): Double {
        var result = 1.0
        repeat(power) { result *= this }
        return result
    }
}
