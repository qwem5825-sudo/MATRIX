package com.matrix.calculator.engine

import kotlin.math.*

enum class AngleMode { DEG, RAD }

/** Deterministic recursive-descent parser for scientific calculator expressions. */
object ExpressionEngine {
    fun evaluate(source: String, angleMode: AngleMode = AngleMode.DEG): Double {
        val normalized = source.replace("×", "*").replace("÷", "/").replace("−", "-").replace("π", "pi").replace(" ", "")
        val parser = Parser(normalized, angleMode)
        val value = parser.expression()
        if (!parser.atEnd()) throw IllegalArgumentException("Unexpected input at ${parser.position()}")
        if (!value.isFinite()) throw ArithmeticException("Result is outside the real number range")
        return value
    }
    fun format(value: Double): String {
        if (value == 0.0) return "0"
        if (abs(value) >= 1e12 || abs(value) < 1e-8) return "%.8E".format(java.util.Locale.US, value)
        return "%.10f".format(java.util.Locale.US, value).trimEnd('0').trimEnd('.')
    }
    private class Parser(private val s: String, private val mode: AngleMode) {
        private var i = 0
        fun position() = i
        fun atEnd() = i >= s.length
        private fun peek() = s.getOrNull(i)
        private fun eat(c: Char) = if (peek() == c) { i++; true } else false
        fun expression(): Double {
            var v = term()
            while (true) v = when { eat('+') -> v + term(); eat('-') -> v - term(); else -> return v }
        }
        private fun term(): Double {
            var v = power()
            while (true) v = when {
                eat('*') -> v * power()
                eat('/') -> { val d = power(); if (d == 0.0) throw ArithmeticException("Division by zero"); v / d }
                else -> return v
            }
        }
        private fun power(): Double { val b = unary(); return if (eat('^')) b.pow(power()) else b }
        private fun unary(): Double = when { eat('+') -> unary(); eat('-') -> -unary(); else -> primary() }
        private fun primary(): Double {
            if (eat('(')) { val v = expression(); if (!eat(')')) throw IllegalArgumentException("Missing closing parenthesis"); return v }
            val c = peek() ?: throw IllegalArgumentException("Incomplete expression")
            if (c.isDigit() || c == '.') return number()
            if (c.isLetter()) {
                val start = i
                while (peek()?.isLetter() == true) i++
                val name = s.substring(start, i)
                if (name == "pi") return Math.PI
                if (name == "e") return Math.E
                if (!eat('(')) throw IllegalArgumentException("Expected ( after $name")
                val a = expression()
                if (!eat(')')) throw IllegalArgumentException("Missing ) after $name")
                val r = if (mode == AngleMode.DEG) Math.toRadians(a) else a
                return when (name) {
                    "sqrt" -> sqrt(a); "sin" -> sin(r); "cos" -> cos(r); "tan" -> tan(r)
                    "asin" -> angle(asin(a)); "acos" -> angle(acos(a)); "atan" -> angle(atan(a))
                    "ln" -> ln(a); "log" -> log10(a); "abs" -> abs(a); "exp" -> exp(a)
                    "floor" -> floor(a); "ceil" -> ceil(a)
                    else -> throw IllegalArgumentException("Unknown function: $name")
                }
            }
            throw IllegalArgumentException("Unexpected character: $c")
        }
        private fun angle(r: Double) = if (mode == AngleMode.DEG) Math.toDegrees(r) else r
        private fun number(): Double {
            val start = i; var dot = false
            while (peek()?.let { it.isDigit() || (it == '.' && !dot) } == true) { if (peek() == '.') dot = true; i++ }
            if (peek() == 'E' || peek() == 'e') {
                i++; if (peek() == '+' || peek() == '-') i++
                if (peek()?.isDigit() != true) throw IllegalArgumentException("Invalid exponent")
                while (peek()?.isDigit() == true) i++
            }
            return s.substring(start, i).toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number")
        }
    }
}
