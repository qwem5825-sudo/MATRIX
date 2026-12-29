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
            .replace("-", "−")
        val fractions = Regex("""(?<![A-Za-z0-9.])([0-9]+(?:[.][0-9]+)?)/([0-9]+(?:[.][0-9]+)?)(?![A-Za-z0-9.])""")
            .replace(normalized) { "${it.groupValues[1]}⁄${it.groupValues[2]}" }
        val division = fractions.replace("/", "÷")
        return Regex("""\^\(([^()]*)\)""").replace(division) { match ->
            val exponent = match.groupValues[1]
            if (exponent.isNotEmpty() && exponent.all { it in superscript }) {
                exponent.map { superscript.getValue(it) }.joinToString("")
            } else "^($exponent)"
        }
    }
}
