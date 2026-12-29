package com.matrix.calculator

import java.math.BigInteger
import kotlin.math.*

data class ComplexNumber(val real: Double, val imaginary: Double = 0.0) {
    init { require(real.isFinite() && imaginary.isFinite()) { "Complex components must be finite" } }
    operator fun plus(other: ComplexNumber) = ComplexNumber(real + other.real, imaginary + other.imaginary)
    operator fun minus(other: ComplexNumber) = ComplexNumber(real - other.real, imaginary - other.imaginary)
    operator fun times(other: ComplexNumber) = ComplexNumber(real * other.real - imaginary * other.imaginary, real * other.imaginary + imaginary * other.real)
    operator fun div(other: ComplexNumber): ComplexNumber {
        val scale = other.real * other.real + other.imaginary * other.imaginary
        require(scale != 0.0) { "Cannot divide by zero complex number" }
        return ComplexNumber((real * other.real + imaginary * other.imaginary) / scale, (imaginary * other.real - real * other.imaginary) / scale)
    }
    fun magnitude() = hypot(real, imaginary)
    fun argument() = atan2(imaginary, real)
    fun conjugate() = ComplexNumber(real, -imaginary)
    fun sqrt(): ComplexNumber {
        val r = magnitude()
        val x = sqrt(max(0.0, (r + real) / 2.0))
        val y = sqrt(max(0.0, (r - real) / 2.0)) * if (imaginary < 0) -1 else 1
        return ComplexNumber(x, y)
    }
    fun format(precision: Int = 8): String {
        fun f(v: Double) = "%.${precision}g".format(java.util.Locale.US, v)
        if (abs(imaginary) < 1e-12) return f(real)
        if (abs(real) < 1e-12) return (if (abs(imaginary - 1.0) < 1e-12) "" else if (abs(imaginary + 1.0) < 1e-12) "-" else f(imaginary)) + "i"
        return f(real) + if (imaginary < 0) " - " + f(abs(imaginary)) + "i" else " + " + f(imaginary) + "i"
    }
}

object ComplexEngine {
    fun polar(magnitude: Double, angleRadians: Double) = ComplexNumber(magnitude * cos(angleRadians), magnitude * sin(angleRadians))
    fun exp(z: ComplexNumber): ComplexNumber {
        val scale = exp(z.real)
        return ComplexNumber(scale * cos(z.imaginary), scale * sin(z.imaginary))
    }
    fun ln(z: ComplexNumber): ComplexNumber {
        require(z.magnitude() > 0.0) { "Complex logarithm is undefined at zero" }
        return ComplexNumber(ln(z.magnitude()), z.argument())
    }
    fun pow(base: ComplexNumber, exponent: ComplexNumber): ComplexNumber {
        if (base.magnitude() == 0.0) {
            require(exponent.real > 0.0 && exponent.imaginary == 0.0) { "Zero to this complex power is undefined" }
            return ComplexNumber(0.0)
        }
        return exp(exponent * ln(base))
    }
}

data class Matrix(val rows: List<List<Double>>) {
    val rowCount get() = rows.size
    val columnCount get() = rows.firstOrNull()?.size ?: 0
    init {
        require(rows.isNotEmpty() && columnCount > 0) { "Matrix cannot be empty" }
        require(rows.all { it.size == columnCount }) { "Matrix rows must have equal length" }
        require(rows.flatten().all { it.isFinite() }) { "Matrix entries must be finite" }
    }
}

object MatrixEngine {
    fun add(a: Matrix, b: Matrix) = elementwise(a, b) { x, y -> x + y }
    fun subtract(a: Matrix, b: Matrix) = elementwise(a, b) { x, y -> x - y }
    private fun elementwise(a: Matrix, b: Matrix, op: (Double, Double) -> Double): Matrix {
        require(a.rowCount == b.rowCount && a.columnCount == b.columnCount) { "Matrix dimensions must match" }
        return Matrix(a.rows.indices.map { r -> a.rows[r].indices.map { c -> op(a.rows[r][c], b.rows[r][c]) } })
    }
    fun multiply(a: Matrix, b: Matrix): Matrix {
        require(a.columnCount == b.rowCount) { "A columns must equal B rows" }
        return Matrix(List(a.rowCount) { r -> List(b.columnCount) { c -> (0 until a.columnCount).sumOf { k -> a.rows[r][k] * b.rows[k][c] } } })
    }
    fun transpose(a: Matrix) = Matrix(List(a.columnCount) { c -> List(a.rowCount) { r -> a.rows[r][c] } })
    fun determinant(a: Matrix): Double {
        require(a.rowCount == a.columnCount) { "Determinant requires a square matrix" }
        val n = a.rowCount
        val m = Array(n) { r -> a.rows[r].toDoubleArray() }
        var sign = 1.0
        var det = 1.0
        for (col in 0 until n) {
            var pivot = col
            for (r in col + 1 until n) if (abs(m[r][col]) > abs(m[pivot][col])) pivot = r
            if (abs(m[pivot][col]) < 1e-14) return 0.0
            if (pivot != col) { val tmp = m[pivot]; m[pivot] = m[col]; m[col] = tmp; sign = -sign }
            val p = m[col][col]
            det *= p
            for (r in col + 1 until n) {
                val factor = m[r][col] / p
                for (c in col + 1 until n) m[r][c] -= factor * m[col][c]
            }
        }
        return det * sign
    }
    fun inverse(a: Matrix): Matrix {
        require(a.rowCount == a.columnCount) { "Inverse requires a square matrix" }
        val n = a.rowCount
        val m = Array(n) { r -> a.rows[r].toDoubleArray() + DoubleArray(n) { c -> if (r == c) 1.0 else 0.0 } }
        for (col in 0 until n) {
            var pivot = col
            for (r in col + 1 until n) if (abs(m[r][col]) > abs(m[pivot][col])) pivot = r
            require(abs(m[pivot][col]) > 1e-14) { "Matrix is singular and has no inverse" }
            val tmp = m[pivot]; m[pivot] = m[col]; m[col] = tmp
            val divisor = m[col][col]
            for (c in 0 until 2 * n) m[col][c] /= divisor
            for (r in 0 until n) if (r != col) {
                val factor = m[r][col]
                for (c in 0 until 2 * n) m[r][c] -= factor * m[col][c]
            }
        }
        return Matrix(List(n) { r -> (n until 2 * n).map { c -> m[r][c] } })
    }
}

data class Vector3(val x: Double, val y: Double, val z: Double) {
    init { require(x.isFinite() && y.isFinite() && z.isFinite()) { "Vector components must be finite" } }
    operator fun plus(v: Vector3) = Vector3(x + v.x, y + v.y, z + v.z)
    operator fun minus(v: Vector3) = Vector3(x - v.x, y - v.y, z - v.z)
    operator fun times(k: Double) = Vector3(x * k, y * k, z * k)
    fun dot(v: Vector3) = x * v.x + y * v.y + z * v.z
    fun cross(v: Vector3) = Vector3(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x)
    fun magnitude() = sqrt(dot(this))
    fun normalized(): Vector3 {
        val length = magnitude()
        require(length > 0.0) { "Zero vector cannot be normalized" }
        return this * (1.0 / length)
    }
    fun angleRadians(v: Vector3): Double {
        val denominator = magnitude() * v.magnitude()
        require(denominator > 0.0) { "Angle with zero vector is undefined" }
        return acos((dot(v) / denominator).coerceIn(-1.0, 1.0))
    }
}

object RadixEngine {
    fun parse(value: String, radix: Int): BigInteger {
        require(radix in 2..36) { "Base must be between 2 and 36" }
        val clean = value.trim().replace("_", "")
        require(clean.isNotEmpty()) { "Enter a number" }
        return BigInteger(clean, radix)
    }
    fun format(value: BigInteger, radix: Int, uppercase: Boolean = true): String {
        require(radix in 2..36) { "Base must be between 2 and 36" }
        val result = value.toString(radix)
        return if (uppercase) result.uppercase() else result
    }
    fun convert(value: String, fromBase: Int, toBase: Int) = format(parse(value, fromBase), toBase)
    fun bitwise(a: Long, b: Long, operation: String): Long = when (operation.uppercase()) {
        "AND" -> a and b
        "OR" -> a or b
        "XOR" -> a xor b
        "NAND" -> (a and b).inv()
        "NOR" -> (a or b).inv()
        "SHL" -> { require(b in 0..63); a shl b.toInt() }
        "SHR" -> { require(b in 0..63); a shr b.toInt() }
        "NOT" -> a.inv()
        else -> throw IllegalArgumentException("Unsupported bitwise operation")
    }
}
