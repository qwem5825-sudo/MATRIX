package com.matrix.calculator

/** Generates expression tables and exports tabular data as standards-compliant CSV. */
object DataTableEngine {
    data class Row(val x: Double, val y: Double)

    fun generate(expression: String, start: Double, end: Double, step: Double): List<Row> {
        require(start.isFinite() && end.isFinite() && step.isFinite() && step != 0.0) { "Invalid table range" }
        require((end - start) * step >= 0.0) { "Step moves away from the end value" }
        val rawCount = kotlin.math.floor((end - start) / step + 1e-10) + 1.0
        require(rawCount.isFinite() && rawCount in 1.0..1000.0) { "A table may contain at most 1000 rows" }
        val count = rawCount.toInt()
        return List(count) { index ->
            val x = start + index * step
            Row(x, CalculatorEngine.evaluate(expression, variables = mapOf("x" to x)))
        }
    }

    fun toCsv(rows: List<Row>): String = buildString {
        append("x,y\r\n")
        rows.forEach { append(it.x).append(',').append(it.y).append("\r\n") }
    }

    fun parseCsv(source: String): List<List<String>> = source.lineSequence()
        .filter { it.isNotBlank() }
        .map { line -> line.split(',').map { it.trim() } }
        .toList()
}
