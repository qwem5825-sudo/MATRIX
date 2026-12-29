package com.matrix.calculator

import java.math.BigInteger

/** Arbitrary-precision integer conversion and fixed-width bitwise utilities. */
object NumberBaseEngine {
    fun parse(value: String, radix: Int): BigInteger {
        require(radix in 2..36) { "Base must be between 2 and 36" }
        val clean = value.trim().replace("_", "")
        require(clean.isNotEmpty()) { "Enter a number" }
        return BigInteger(clean, radix)
    }

    fun convert(value: String, sourceBase: Int, targetBase: Int): String {
        require(targetBase in 2..36) { "Target base must be between 2 and 36" }
        return parse(value, sourceBase).toString(targetBase).uppercase()
    }

    fun bitwise(a: String, b: String, radix: Int, operation: String, width: Int = 32): BigInteger {
        require(width in 1..4096) { "Bit width must be between 1 and 4096" }
        val left = parse(a, radix)
        return when (operation.uppercase()) {
            "AND" -> left.and(parse(b, radix))
            "OR" -> left.or(parse(b, radix))
            "XOR" -> left.xor(parse(b, radix))
            "NOT" -> left.not().and(BigInteger.ONE.shiftLeft(width).subtract(BigInteger.ONE))
            "SHL" -> {
                val shift = parse(b, radix).intValueExact()
                require(shift in 0..width) { "Shift amount must be between 0 and the configured bit width" }
                left.shiftLeft(shift)
            }
            "SHR" -> {
                val shift = parse(b, radix).intValueExact()
                require(shift in 0..width) { "Shift amount must be between 0 and the configured bit width" }
                left.shiftRight(shift)
            }
            else -> throw IllegalArgumentException("Unsupported bitwise operation")
        }
    }
}
