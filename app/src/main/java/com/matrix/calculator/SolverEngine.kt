package com.matrix.calculator

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Algebra and numerical solver primitives.
 *
 * The APIs return explicit classifications for degenerate cases rather than
 * silently inventing a numeric answer. Numerical methods document their limits.
 */
object SolverEngine {
    sealed class LinearSolution {
        data class Unique(val x: Double) : LinearSolution()
        object NoSolution : LinearSolution()
        object InfiniteSolutions : LinearSolution()
    }

    sealed class QuadraticSolution {
        data class TwoReal(val first: Double, val second: Double) : QuadraticSolution()
        data class OneReal(val value: Double) : QuadraticSolution()
        data class TwoComplex(val realPart: Double, val imaginaryMagnitude: Double) : QuadraticSolution()
        object InfiniteSolutions : QuadraticSolution()
        object NoSolution : QuadraticSolution()
    }

    data class System2x2(val x: Double, val y: Double)

    data class Interval(
        val lower: Double?,
        val lowerInclusive: Boolean,
        val upper: Double?,
        val upperInclusive: Boolean
    ) {
        fun contains(value: Double): Boolean {
            val aboveLower = lower?.let { if (lowerInclusive) value >= it else value > it } ?: true
            val belowUpper = upper?.let { if (upperInclusive) value <= it else value < it } ?: true
            return aboveLower && belowUpper
        }
    }

    data class RootResult(val value: Double, val iterations: Int, val residual: Double)

    fun solveLinear(a: Double, b: Double, epsilon: Double = 1e-12): LinearSolution {
        requireFinite(a, b, epsilon)
        require(epsilon > 0.0) { "Tolerance must be positive" }
        if (abs(a) <= epsilon) {
            return if (abs(b) <= epsilon) LinearSolution.InfiniteSolutions else LinearSolution.NoSolution
        }
        return LinearSolution.Unique(finiteResult(-b / a, "Linear solution is outside numeric range"))
    }

    fun solveQuadratic(a: Double, b: Double, c: Double, epsilon: Double = 1e-12): QuadraticSolution {
        requireFinite(a, b, c, epsilon)
        require(epsilon > 0.0) { "Tolerance must be positive" }
        if (abs(a) <= epsilon) {
            return when (val linear = solveLinear(b, c, epsilon)) {
                is LinearSolution.Unique -> QuadraticSolution.OneReal(linear.x)
                LinearSolution.NoSolution -> QuadraticSolution.NoSolution
                LinearSolution.InfiniteSolutions -> QuadraticSolution.InfiniteSolutions
            }
        }
        val bSquared = b * b
        val fourAC = 4.0 * a * c
        val discriminant = bSquared - fourAC
        val scale = maxOf(1.0, abs(bSquared), abs(fourAC))
        if (!discriminant.isFinite() || !scale.isFinite()) {
            throw ArithmeticException("Quadratic coefficients exceed numeric range")
        }
        val threshold = epsilon * scale
        if (!threshold.isFinite()) throw ArithmeticException("Quadratic tolerance exceeds numeric range")
        if (discriminant > threshold) {
            val root = sqrt(discriminant)
            // Stable quadratic formula avoids cancellation for widely separated roots.
            val q = -0.5 * (b + if (b >= 0.0) root else -root)
            val r1 = finiteResult(q / a, "Quadratic root is outside numeric range")
            val r2 = finiteResult(if (q == 0.0) (-b - root) / (2.0 * a) else c / q,
                "Quadratic root is outside numeric range")
            return QuadraticSolution.TwoReal(minOf(r1, r2), maxOf(r1, r2))
        }
        if (discriminant >= -threshold) {
            return QuadraticSolution.OneReal(finiteResult(-b / (2.0 * a), "Quadratic root is outside numeric range"))
        }
        return QuadraticSolution.TwoComplex(
            finiteResult(-b / (2.0 * a), "Complex root is outside numeric range"),
            finiteResult(sqrt(-discriminant) / (2.0 * abs(a)), "Complex root is outside numeric range")
        )
    }

    /** Solves a*x+b*y=e and c*x+d*y=f using a determinant test. */
    fun solveSystem2x2(
        a: Double, b: Double, e: Double,
        c: Double, d: Double, f: Double,
        epsilon: Double = 1e-12
    ): System2x2? {
        requireFinite(a, b, e, c, d, f, epsilon)
        require(epsilon > 0.0) { "Tolerance must be positive" }
        val ad = a * d
        val bc = b * c
        val determinant = ad - bc
        if (!determinant.isFinite() || !ad.isFinite() || !bc.isFinite()) {
            throw ArithmeticException("System coefficients exceed numeric range")
        }
        val determinantTolerance = epsilon * maxOf(1.0, abs(ad), abs(bc))
        if (!determinantTolerance.isFinite()) {
            throw ArithmeticException("System tolerance exceeds numeric range")
        }
        if (abs(determinant) <= determinantTolerance) return null
        return System2x2(
            x = finiteResult((e * d - b * f) / determinant, "System solution is outside numeric range"),
            y = finiteResult((a * f - e * c) / determinant, "System solution is outside numeric range")
        )
    }

    /** Solves a*x+b relation 0 for <, <=, >, or >=. Null bounds mean infinity. */
    fun solveLinearInequality(a: Double, b: Double, relation: String, epsilon: Double = 1e-12): Interval? {
        requireFinite(a, b, epsilon)
        require(relation in setOf("<", "<=", ">", ">=")) { "Unsupported inequality relation" }
        require(epsilon > 0.0) { "Tolerance must be positive" }
        if (abs(a) <= epsilon) {
            val truth = when (relation) {
                "<" -> b < 0.0
                "<=" -> b <= 0.0
                ">" -> b > 0.0
                else -> b >= 0.0
            }
            return if (truth) Interval(null, false, null, false) else null
        }
        val boundary = finiteResult(-b / a, "Inequality boundary is outside numeric range")
        val pointsRight = (a > 0.0 && relation.startsWith("<").not()) ||
            (a < 0.0 && relation.startsWith("<"))
        val inclusive = relation.endsWith("=")
        return if (pointsRight) Interval(boundary, inclusive, null, false)
        else Interval(null, false, boundary, inclusive)
    }

    /**
     * Bisection root finder. Requires a sign-changing bracket (or an endpoint root).
     * It is guaranteed to converge for continuous functions on that bracket.
     */
    fun bisect(
        lower: Double,
        upper: Double,
        tolerance: Double = 1e-10,
        maxIterations: Int = 200,
        function: (Double) -> Double
    ): RootResult {
        requireFinite(lower, upper, tolerance)
        require(lower < upper) { "Lower bound must be less than upper bound" }
        require(tolerance > 0.0 && maxIterations > 0) { "Invalid convergence settings" }
        var lo = lower
        var hi = upper
        var flo = function(lo)
        var fhi = function(hi)
        require(flo.isFinite() && fhi.isFinite()) { "Function is not finite at bracket endpoints" }
        if (flo == 0.0) return RootResult(lo, 0, 0.0)
        if (fhi == 0.0) return RootResult(hi, 0, 0.0)
        require((flo < 0.0) != (fhi < 0.0)) { "The interval must bracket a sign change" }

        repeat(maxIterations) { index ->
            val mid = lo / 2.0 + hi / 2.0
            val fm = function(mid)
            require(fm.isFinite()) { "Function returned a non-finite value" }
            if (abs(fm) <= tolerance || (hi / 2.0 - lo / 2.0) <= tolerance / 2.0) {
                return RootResult(mid, index + 1, abs(fm))
            }
            if ((flo < 0.0) != (fm < 0.0)) {
                hi = mid
                fhi = fm
            } else {
                lo = mid
                flo = fm
            }
        }
        val midpoint = lo / 2.0 + hi / 2.0
        val residual = function(midpoint)
        require(residual.isFinite()) { "Function returned a non-finite value" }
        return RootResult(midpoint, maxIterations, abs(residual))
    }

    private fun finiteResult(value: Double, message: String): Double {
        if (!value.isFinite()) throw ArithmeticException(message)
        return value
    }

    private fun requireFinite(vararg values: Double) {
        require(values.all { it.isFinite() }) { "All inputs must be finite numbers" }
    }
}
