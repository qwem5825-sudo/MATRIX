package com.matrix.calculator

import kotlin.math.*

/** Deterministic local expression evaluator; no eval, reflection, or network access. */
object CalculatorEngine {
    fun evaluate(source: String, angleMode: AngleMode = AngleMode.DEG, variables: Map<String, Double> = emptyMap()): Double {
        require(variables.values.all { it.isFinite() }) { "Variables must be finite" }
        val parser = Parser(source, angleMode, variables)
        val result = parser.parseExpression()
        parser.expectEnd()
        if (!result.isFinite()) throw ArithmeticException("Result is not a finite number")
        return result
    }

    enum class AngleMode { DEG, RAD }

    private class Parser(private val input: String, private val angleMode: AngleMode, private val variables: Map<String, Double>) {
        private var position = 0
        private fun skipSpaces() { while (position < input.length && input[position].isWhitespace()) position++ }
        private fun peek(): Char? { skipSpaces(); return input.getOrNull(position) }
        private fun consume(c: Char): Boolean {
            skipSpaces()
            if (input.getOrNull(position) == c) { position++; return true }
            return false
        }
        fun expectEnd() {
            skipSpaces()
            require(position == input.length) { "Unexpected input near: " + input.drop(position).take(12) }
        }
        fun parseExpression(): Double = parseAddSub()
        private fun parseAddSub(): Double {
            var value = parseMulDiv()
            while (true) value = when {
                consume('+') -> value + parseMulDiv()
                consume('-') -> value - parseMulDiv()
                else -> return value
            }
        }
        private fun parseMulDiv(): Double {
            var value = parseUnary()
            while (true) value = when {
                consume('*') || consume('×') -> value * parseUnary()
                consume('/') || consume('÷') -> {
                    val divisor = parseUnary()
                    if (divisor == 0.0) throw ArithmeticException("Cannot divide by zero")
                    value / divisor
                }
                else -> return value
            }
        }
        private fun parsePower(): Double {
            val base = parsePrimary()
            return if (consume('^')) base.pow(parseUnary()) else base
        }
        private fun parseUnary(): Double = when {
            consume('+') -> parseUnary()
            consume('-') -> -parseUnary()
            else -> parsePower()
        }
        private fun parsePrimary(): Double {
            if (consume('(')) {
                val value = parseExpression()
                require(consume(')')) { "Missing closing parenthesis" }
                return value
            }
            val c = peek() ?: throw IllegalArgumentException("Enter an expression")
            if (c.isDigit() || c == '.') return parseNumber()
            if (c.isLetter() || c == 'π') {
                val name = parseName().lowercase()
                if (name == "pi" || name == "π") return Math.PI
                if (name == "e") return Math.E
                variables[name]?.let { return it }
                val argument = parsePrimary()
                val radians = if (angleMode == AngleMode.DEG) Math.toRadians(argument) else argument
                return when (name) {
                    "sin" -> sin(radians)
                    "cos" -> cos(radians)
                    "tan" -> tan(radians)
                    "asin" -> angleResult(asin(argument))
                    "acos" -> angleResult(acos(argument))
                    "atan" -> angleResult(atan(argument))
                    "sqrt" -> sqrt(argument)
                    "cbrt" -> cbrt(argument)
                    "ln" -> ln(argument)
                    "log" -> log10(argument)
                    "abs" -> abs(argument)
                    "exp" -> exp(argument)
                    "floor" -> floor(argument)
                    "ceil" -> ceil(argument)
                    else -> throw IllegalArgumentException("Unknown function: " + name)
                }
            }
            throw IllegalArgumentException("Unexpected character: " + c)
        }
        private fun angleResult(value: Double) =
            if (angleMode == AngleMode.DEG) Math.toDegrees(value) else value

        private fun parseName(): String {
            skipSpaces()
            val start = position
            if (input.getOrNull(position) == 'π') position++
            else while (position < input.length && input[position].isLetter()) position++
            return input.substring(start, position)
        }

        /** Accepts ordinary decimals and calculator-style mixed fractions such as 2 3/4. */
        private fun parseNumber(): Double {
            skipSpaces()
            val start = position
            var dot = false
            while (position < input.length) {
                val c = input[position]
                if (c.isDigit()) position++
                else if (c == '.' && !dot) { dot = true; position++ }
                else break
            }
            val wholeText = input.substring(start, position)
            val whole = wholeText.toDouble()
            val wholeEnd = position
            if (input.getOrNull(position) == 'e' || input.getOrNull(position) == 'E') {
                val exponentStart = position
                position++
                var exponentSign = 1
                if (input.getOrNull(position) == '+' || input.getOrNull(position) == '-') {
                    if (input[position] == '-') exponentSign = -1
                    position++
                }
                val exponentDigitsStart = position
                while (position < input.length && input[position].isDigit()) position++
                if (position > exponentDigitsStart) {
                    val exponent = input.substring(exponentDigitsStart, position).toIntOrNull()
                        ?: throw ArithmeticException("Scientific exponent is out of range")
                    val value = whole * 10.0.pow((exponent * exponentSign).toDouble())
                    if (!value.isFinite()) throw ArithmeticException("Scientific result is not finite")
                    return value
                }
                position = exponentStart
            }
            if (dot || whole % 1.0 != 0.0) return whole

            while (position < input.length && input[position].isWhitespace()) position++
            if (position == wholeEnd || input.getOrNull(position)?.isDigit() != true) {
                position = wholeEnd
                return whole
            }

            val numeratorStart = position
            while (position < input.length && input[position].isDigit()) position++
            val numerator = input.substring(numeratorStart, position).toDoubleOrNull()
            if (numerator == null || !consume('/')) {
                position = wholeEnd
                return whole
            }
            skipSpaces()
            val denominatorStart = position
            while (position < input.length && input[position].isDigit()) position++
            val denominator = input.substring(denominatorStart, position).toDoubleOrNull()
            if (denominator == null || denominator == 0.0) {
                position = wholeEnd
                return whole
            }
            return whole + numerator / denominator
        }
    }
}
