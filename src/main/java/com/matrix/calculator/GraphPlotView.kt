package com.matrix.calculator

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.abs

/** Lightweight offline function plot with a movable trace marker. */
class GraphPlotView(
    context: Context,
    private val expression: String,
    private val xMin: Double,
    private val xMax: Double,
    private val yMin: Double,
    private val yMax: Double,
    private val angleMode: CalculatorEngine.AngleMode = CalculatorEngine.AngleMode.RAD
) : View(context) {
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x557A806F; strokeWidth = 1f }
    private val axis = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFB7A16B.toInt(); strokeWidth = 2f }
    private val curve = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFC85A.toInt(); strokeWidth = 3.5f; style = Paint.Style.STROKE }
    private val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFF7755.toInt(); style = Paint.Style.FILL }
    private var traceX: Double? = null
    var traceLabel: ((String) -> Unit)? = null

    init {
        require(xMin.isFinite() && xMax.isFinite() && yMin.isFinite() && yMax.isFinite())
        require(xMin < xMax && yMin < yMax)
        setBackgroundColor(0xFF15191F.toInt())
    }

    fun setTrace(value: Double) { traceX = value.coerceIn(xMin, xMax); invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = 42f; val top = 18f; val right = width - 18f; val bottom = height - 34f
        if (right <= left || bottom <= top) return
        fun px(x: Double) = left + ((x - xMin) / (xMax - xMin)).toFloat() * (right - left)
        fun py(y: Double) = bottom - ((y - yMin) / (yMax - yMin)).toFloat() * (bottom - top)
        for (i in 0..10) {
            val x = left + i * (right - left) / 10f
            val y = top + i * (bottom - top) / 10f
            canvas.drawLine(x, top, x, bottom, grid)
            canvas.drawLine(left, y, right, y, grid)
        }
        if (xMin <= 0.0 && xMax >= 0.0) canvas.drawLine(px(0.0), top, px(0.0), bottom, axis)
        if (yMin <= 0.0 && yMax >= 0.0) canvas.drawLine(left, py(0.0), right, py(0.0), axis)
        val path = Path()
        var active = false
        val samples = 500
        for (i in 0..samples) {
            val x = xMin + (xMax - xMin) * i / samples
            val y = runCatching { CalculatorEngine.evaluate(expression, angleMode, mapOf("x" to x)) }.getOrNull()
            if (y == null || !y.isFinite() || y < yMin - abs(yMax - yMin) || y > yMax + abs(yMax - yMin)) {
                active = false
                continue
            }
            val xx = px(x); val yy = py(y.coerceIn(yMin, yMax))
            if (!active) { path.moveTo(xx, yy); active = true } else path.lineTo(xx, yy)
        }
        canvas.drawPath(path, curve)
        traceX?.let { x ->
            val y = runCatching { CalculatorEngine.evaluate(expression, angleMode, mapOf("x" to x)) }.getOrNull()
            if (y != null && y.isFinite() && y in yMin..yMax) {
                canvas.drawCircle(px(x), py(y), 7f, marker)
                traceLabel?.invoke("x = $x    y = $y")
            } else traceLabel?.invoke("x = $x    y is outside the visible range")
        }
    }
}
