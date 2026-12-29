package com.matrix.calculator

/** Human-friendly LCD preview while the editable source keeps stable cursor positions. */
object ExpressionDisplay {
    private val superscript = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻', '−' to '⁻'
    )

    fun pretty(source: String): String {
        val normalized = source
            .replace("sqrt(", "√(")
            .replace("pi", "π")
            .replace("*", "×")
            .replace("/", "÷")
            .replace("-", "−")
        return Regex("""\^\(([^()]*)\)""").replace(normalized) { match ->
            val exponent = match.groupValues[1]
            if (exponent.isNotEmpty() && exponent.all { it in superscript }) {
                exponent.map { superscript.getValue(it) }.joinToString("")
            } else "^($exponent)"
        }
    }
}
