package com.matrix.calculator

import java.math.BigInteger

/** Arbitrary-precision integer conversion and unsigned fixed-width bitwise utilities. */
object NumberBaseEngine {
    fun parse(value: String, radix: Int): BigInteger {
        require(radix in 2..36) { "Base must be between 2 and 36" }
        val clean = value.trim().replace("_", "")
        require(clean.isNotEmpty()) { "Enter a number" }
        return BigInteger(clean, radix)
    }

    fun convert(value: String, sourceBase: Int, targetBase: Int): String {
        require(sourceBase in 2..36 && targetBase in 2..36) { "Base must be between 2 and 36" }
        return parse(value, sourceBase).toString(targetBase).uppercase()
    }

    /**
     * Operates on an unsigned, fixed-width bit pattern. Inputs and every result
     * are masked to [width], so shifts cannot silently grow beyond the display.
     */
    fun bitwise(a: String, b: String, radix: Int, operation: String, width: Int = 32): BigInteger {
        require(radix in 2..36) { "Base must be between 2 and 36" }
        require(width in 1..4096) { "Bit width must be between 1 and 4096" }
        val mask = BigInteger.ONE.shiftLeft(width).subtract(BigInteger.ONE)
        val left = parse(a, radix).and(mask)
        val op = operation.trim().uppercase()
        val result = when (op) {
            "AND" -> left.and(parse(b, radix).and(mask))
            "OR" -> left.or(parse(b, radix).and(mask))
            "XOR" -> left.xor(parse(b, radix).and(mask))
            "NOT" -> left.xor(mask)
            "SHL", "SHR" -> {
                val shift = parse(b, radix).intValueExact()
                require(shift in 0..width) { "Shift amount must be between 0 and the configured bit width" }
                if (op == "SHL") left.shiftLeft(shift).and(mask)
                else left.shiftRight(shift)
            }
            else -> throw IllegalArgumentException("Unsupported bitwise operation")
        }
        return result.and(mask)
    }
}
