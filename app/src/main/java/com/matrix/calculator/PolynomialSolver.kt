package com.matrix.calculator

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow

/** Finds all distinct real roots of a polynomial (coefficients ordered highest degree first). */
object PolynomialSolver {
    fun realRoots(coefficients: List<Double>, tolerance: Double = 1e-9): List<Double> {
        require(coefficients.isNotEmpty()) { "At least one coefficient is required" }
        require(coefficients.all { it.isFinite() }) { "Coefficients must be finite" }
        require(tolerance.isFinite() && tolerance > 0.0) { "Tolerance must be positive" }
        val scale = coefficients.maxOf { abs(it) }
        if (scale == 0.0) return emptyList()
        val trimmed = coefficients.dropWhile { abs(it) <= tolerance * scale }
        if (trimmed.size <= 1) return emptyList()
        require(trimmed.size <= 10) { "Polynomial degree is limited to 9" }
        if (trimmed.size == 2) return listOf(-trimmed[1] / trimmed[0])

        val leading = trimmed.first()
        val normalized = trimmed.map { it / leading }
        val degree = normalized.size - 1
        val bound = 1.0 + normalized.drop(1).maxOf { abs(it) }
        val critical = realRoots(derivativeCoefficients(normalized), tolerance)
            .filter { it > -bound && it < bound }
            .sorted()
        val points = (listOf(-bound) + critical + listOf(bound)).distinct()
        val roots = mutableListOf<Double>()

        fun addIfRoot(x: Double) {
            val value = evaluate(normalized, x)
            val magnitude = normalized.indices.sumOf { i ->
                abs(normalized[i]) * max(1.0, abs(x)).pow(degree - i)
            }.coerceAtLeast(1.0)
            if (abs(value) <= tolerance * magnitude * 10.0 &&
                roots.none { abs(it - x) <= tolerance * max(1.0, abs(x)) * 20.0 }) {
                roots += x
            }
        }

        points.forEach(::addIfRoot)
        for (i in 0 until points.lastIndex) {
            var lo = points[i]
            var hi = points[i + 1]
            var flo = evaluate(normalized, lo)
            val fhi = evaluate(normalized, hi)
            if (!flo.isFinite() || !fhi.isFinite() || flo == 0.0 || fhi == 0.0 ||
                (flo < 0.0) == (fhi < 0.0)) continue
            for (iteration in 0 until 220) {
                val mid = lo + (hi - lo) / 2.0
                val fm = evaluate(normalized, mid)
                if (abs(fm) <= tolerance || (hi - lo) <= tolerance * max(1.0, abs(mid))) {
                    lo = mid
                    hi = mid
                    break
                }
                if ((flo < 0.0) != (fm < 0.0)) hi = mid
                else { lo = mid; flo = fm }
            }
            val root = lo + (hi - lo) / 2.0
            if (roots.none { abs(it - root) <= tolerance * max(1.0, abs(root)) * 20.0 }) roots += root
        }
        return roots.sorted()
    }

    fun evaluate(coefficients: List<Double>, x: Double): Double {
        require(x.isFinite()) { "x must be finite" }
        return coefficients.fold(0.0) { acc, coefficient -> acc * x + coefficient }
    }

    private fun derivativeCoefficients(coefficients: List<Double>): List<Double> {
        val degree = coefficients.size - 1
        return coefficients.dropLast(1).mapIndexed { index, value -> value * (degree - index) }
    }

    private fun Double.pow(exponent: Int): Double = this.pow(exponent.toDouble())
}
