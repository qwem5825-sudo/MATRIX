package com.matrix.calculator

/** Human-friendly LCD preview while the editable source keeps stable cursor positions. */
object ExpressionDisplay {
    fun pretty(source: String): String = source
        .replace("sqrt(", "√(")
        .replace("pi", "π")
        .replace("*", "×")
        .replace("/", "÷")
        .replace("-", "−")
}
