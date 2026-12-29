package com.matrix.calculator

import kotlin.math.acos
import kotlin.math.sqrt

/** Rectangular matrix and vector operations for small scientific-calculator workloads. */
data class NumericMatrix(val rows: List<List<Double>>) {
    val rowCount = rows.size
    val columnCount = rows.firstOrNull()?.size ?: 0

    init {
        require(rows.isNotEmpty() && columnCount > 0) { "Matrix cannot be empty" }
        require(rows.all { it.size == columnCount }) { "Matrix rows must have equal length" }
        require(rows.flatten().all { it.isFinite() }) { "Matrix values must be finite" }
    }

    operator fun plus(other: NumericMatrix): NumericMatrix {
        requireSameShape(other)
        return NumericMatrix(rows.indices.map { r -> rows[r].indices.map { c -> rows[r][c] + other.rows[r][c] } })
    }

    operator fun minus(other: NumericMatrix): NumericMatrix {
        requireSameShape(other)
        return NumericMatrix(rows.indices.map { r -> rows[r].indices.map { c -> rows[r][c] - other.rows[r][c] } })
    }

    operator fun times(other: NumericMatrix): NumericMatrix {
        require(columnCount == other.rowCount) { "Matrix dimensions do not match for multiplication" }
        return NumericMatrix(List(rowCount) { r ->
            List(other.columnCount) { c ->
                (0 until columnCount).sumOf { k -> rows[r][k] * other.rows[k][c] }
            }
        })
    }

    fun transpose() = NumericMatrix(List(columnCount) { c -> List(rowCount) { r -> rows[r][c] } })

    fun determinant(): Double {
        require(rowCount == columnCount) { "Determinant requires a square matrix" }
        val a = rows.map { it.toMutableList() }.toMutableList()
        var sign = 1.0
        var det = 1.0
        val matrixScale = rows.flatten().maxOf { kotlin.math.abs(it) }
        if (matrixScale == 0.0) return 0.0
        val pivotTolerance = matrixScale * 1e-14
        for (col in 0 until rowCount) {
            var pivot = col
            for (r in col + 1 until rowCount) if (kotlin.math.abs(a[r][col]) > kotlin.math.abs(a[pivot][col])) pivot = r
            if (kotlin.math.abs(a[pivot][col]) <= pivotTolerance) return 0.0
            if (pivot != col) { val tmp = a[pivot]; a[pivot] = a[col]; a[col] = tmp; sign = -sign }
            val p = a[col][col]
            det *= p
            for (r in col + 1 until rowCount) {
                val factor = a[r][col] / p
                for (c in col + 1 until rowCount) a[r][c] -= factor * a[col][c]
            }
        }
        return det * sign
    }

    fun inverse(): NumericMatrix {
        require(rowCount == columnCount) { "Inverse requires a square matrix" }
        val n = rowCount
        val matrixScale = rows.flatten().maxOf { kotlin.math.abs(it) }
        require(matrixScale > 0.0) { "Matrix is singular and has no inverse" }
        val pivotTolerance = matrixScale * 1e-14
        val a = List(n) { r -> (rows[r] + List(n) { c -> if (r == c) 1.0 else 0.0 }).toMutableList() }.toMutableList()
        for (col in 0 until n) {
            val pivot = (col until n).maxByOrNull { kotlin.math.abs(a[it][col]) }!!
            require(kotlin.math.abs(a[pivot][col]) > pivotTolerance) { "Matrix is singular and has no inverse" }
            val tmp = a[pivot]; a[pivot] = a[col]; a[col] = tmp
            val divisor = a[col][col]
            for (c in 0 until 2 * n) a[col][c] /= divisor
            for (r in 0 until n) if (r != col) {
                val factor = a[r][col]
                for (c in 0 until 2 * n) a[r][c] -= factor * a[col][c]
            }
        }
        return NumericMatrix(a.map { it.drop(n) })
    }

    private fun requireSameShape(other: NumericMatrix) {
        require(rowCount == other.rowCount && columnCount == other.columnCount) { "Matrix dimensions must match" }
    }

    companion object {
        fun parse(source: String): NumericMatrix {
            val rows = source.trim().split(Regex("[;\\n]+")).map { line ->
                line.trim().split(Regex("[,\\s]+")).filter { it.isNotBlank() }.map { it.toDouble() }
            }
            return NumericMatrix(rows)
        }
    }
}

object VectorEngine {
    fun parse(source: String): List<Double> {
        val values = source.trim().split(Regex("[,\\s]+")).filter { it.isNotBlank() }.map { it.toDouble() }
        require(values.isNotEmpty() && values.all { it.isFinite() }) { "Enter finite vector components" }
        return values
    }

    fun dot(a: List<Double>, b: List<Double>): Double {
        require(a.size == b.size) { "Vector dimensions must match" }
        return a.indices.sumOf { a[it] * b[it] }
    }

    fun cross(a: List<Double>, b: List<Double>): List<Double> {
        require(a.size == 3 && b.size == 3) { "Cross product requires two 3D vectors" }
        return listOf(
            a[1] * b[2] - a[2] * b[1],
            a[2] * b[0] - a[0] * b[2],
            a[0] * b[1] - a[1] * b[0]
        )
    }

    fun magnitude(a: List<Double>): Double = sqrt(a.sumOf { it * it })

    fun angleDegrees(a: List<Double>, b: List<Double>): Double {
        val denominator = magnitude(a) * magnitude(b)
        require(denominator > 0.0) { "Angle is undefined for a zero vector" }
        return Math.toDegrees(acos((dot(a, b) / denominator).coerceIn(-1.0, 1.0)))
    }
}
