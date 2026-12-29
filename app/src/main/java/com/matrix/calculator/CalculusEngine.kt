package com.matrix.calculator

import kotlin.math.abs
import kotlin.math.max

/** Numerical calculus helpers. Results are approximations, never symbolic proofs. */
object CalculusEngine {
    enum class LimitDirection { BOTH, LEFT, RIGHT }

    fun derivative(
        expression: String,
        at: Double,
        angleMode: CalculatorEngine.AngleMode = CalculatorEngine.AngleMode.RAD,
        step: Double = 1e-5
    ): Double {
        require(at.isFinite() && step.isFinite() && step > 0.0) { "Invalid derivative input" }
        val h = step * max(1.0, abs(at))
        val left = evaluate(expression, at - h, angleMode)
        val right = evaluate(expression, at + h, angleMode)
        return finite((right - left) / (2.0 * h))
    }

    fun limit(
        expression: String,
        at: Double,
        direction: LimitDirection = LimitDirection.BOTH,
        angleMode: CalculatorEngine.AngleMode = CalculatorEngine.AngleMode.RAD,
        initialStep: Double = 1e-2,
        iterations: Int = 18
    ): Double {
        require(at.isFinite() && initialStep.isFinite() && initialStep > 0.0 && iterations >= 3) {
            "Invalid limit settings"
        }
        var left = Double.NaN
        var right = Double.NaN
        var previous = Double.NaN
        var current = Double.NaN
        var h = initialStep * max(1.0, abs(at))
        repeat(iterations) {
            if (direction != LimitDirection.RIGHT) left = evaluate(expression, at - h, angleMode)
            if (direction != LimitDirection.LEFT) right = evaluate(expression, at + h, angleMode)
            current = when (direction) {
                LimitDirection.LEFT -> left
                LimitDirection.RIGHT -> right
                LimitDirection.BOTH -> (left + right) / 2.0
            }
            if (direction == LimitDirection.BOTH) {
                val scale = max(1.0, max(abs(left), abs(right)))
                if (abs(left - right) <= 1e-7 * scale) return finite(current)
            } else if (previous.isFinite() &&
                abs(current - previous) <= 1e-8 * max(1.0, abs(current))) {
                return finite(current)
            }
            previous = current
            h /= 2.0
        }
        if (direction == LimitDirection.BOTH) {
            require(abs(left - right) <= 1e-4 * max(1.0, max(abs(left), abs(right)))) {
                "Two-sided limit does not agree"
            }
        }
        return finite(current)
    }

    fun integrate(
        expression: String,
        lower: Double,
        upper: Double,
        angleMode: CalculatorEngine.AngleMode = CalculatorEngine.AngleMode.RAD,
        tolerance: Double = 1e-8,
        maxIntervals: Int = 262144
    ): Double {
        require(lower.isFinite() && upper.isFinite() && tolerance.isFinite() && tolerance > 0.0) {
            "Invalid integration settings"
        }
        require(maxIntervals >= 4) { "Too few integration intervals" }
        if (lower == upper) return 0.0
        if (lower > upper) return -integrate(expression, upper, lower, angleMode, tolerance, maxIntervals)
        var intervals = 32
        var previous = simpson(expression, lower, upper, intervals, angleMode)
        while (intervals * 2 <= maxIntervals) {
            intervals *= 2
            val current = simpson(expression, lower, upper, intervals, angleMode)
            if (abs(current - previous) <= tolerance * max(1.0, abs(current))) return finite(current)
            previous = current
        }
        return finite(previous)
    }

    private fun simpson(
        expression: String,
        lower: Double,
        upper: Double,
        intervals: Int,
        angleMode: CalculatorEngine.AngleMode
    ): Double {
        val h = (upper - lower) / intervals
        var sum = evaluate(expression, lower, angleMode) + evaluate(expression, upper, angleMode)
        for (i in 1 until intervals) {
            val value = evaluate(expression, lower + i * h, angleMode)
            sum += if (i % 2 == 0) 2.0 * value else 4.0 * value
        }
        return finite(sum * h / 3.0)
    }

    private fun evaluate(expression: String, x: Double, angleMode: CalculatorEngine.AngleMode) =
        CalculatorEngine.evaluate(expression, angleMode, mapOf("x" to x))

    private fun finite(value: Double): Double {
        if (!value.isFinite()) throw ArithmeticException("Numerical result is not finite")
        return value
    }
}
