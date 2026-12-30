package com.matrix.calculator

import android.graphics.Canvas
import android.graphics.Paint
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ReplacementSpan

/** LCD expression formatting plus true stacked-fraction rendering in the preview. */
object ExpressionDisplay {
    private val superscript = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻', '−' to '⁻'
    )

    fun pretty(source: String): String {
        val normalized = source
            .replace("sqrt(", "√(")
            .replace(Regex("(?i)(?<![A-Za-z])pi(?![A-Za-z])"), "π")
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

    /**
     * Converts numeric fraction tokens into a single typographic unit. The source
     * expression remains plain text, so parser input and cursor positions are stable.
     */
    fun styled(source: String): CharSequence {
        val display = SpannableStringBuilder(pretty(source))
        val pattern = Regex("""(?<![A-Za-z0-9.])(?:[0-9]+\s+)?([0-9]+(?:[.][0-9]+)?)⁄([0-9]+(?:[.][0-9]+)?)(?![A-Za-z0-9.])""")
        pattern.findAll(display).forEach { match ->
            val start = match.groups[1]!!.range.first
            val end = match.groups[2]!!.range.last + 1
            display.setSpan(StackedFractionSpan(), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return display
    }
}

/** Draws numerator and denominator on separate baselines with a real fraction bar. */
private class StackedFractionSpan : ReplacementSpan() {
    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int {
        val parts = text.subSequence(start, end).toString().split('⁄', limit = 2)
        val fractionPaint = Paint(paint).apply { textSize = paint.textSize * SCALE }
        val width = maxOf(
            fractionPaint.measureText(parts.getOrElse(0) { "" }),
            fractionPaint.measureText(parts.getOrElse(1) { "" })
        )
        fm?.let {
            val halfHeight = (paint.textSize * 0.78f).toInt()
            it.ascent = minOf(it.ascent, -halfHeight)
            it.descent = maxOf(it.descent, halfHeight / 2)
            it.top = minOf(it.top, it.ascent)
            it.bottom = maxOf(it.bottom, it.descent)
        }
        return width.toInt() + (paint.textSize * 0.22f).toInt()
    }

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val parts = text.subSequence(start, end).toString().split('⁄', limit = 2)
        if (parts.size != 2) return
        val p = Paint(paint).apply {
            textSize = paint.textSize * SCALE
            textAlign = Paint.Align.CENTER
        }
        val center = x + getSize(paint, text, start, end, null) / 2f
        val gap = paint.textSize * 0.12f
        val numeratorBaseline = y - paint.textSize * 0.12f
        val denominatorBaseline = y + paint.textSize * 0.72f
        canvas.drawText(parts[0], center, numeratorBaseline, p)
        canvas.drawLine(
            x + paint.textSize * 0.04f,
            y + paint.textSize * 0.20f,
            x + getSize(paint, text, start, end, null) - paint.textSize * 0.04f,
            y + paint.textSize * 0.20f,
            Paint(paint).apply { strokeWidth = maxOf(1f, paint.textSize / 18f) }
        )
        canvas.drawText(parts[1], center, denominatorBaseline + gap, p)
    }

    private companion object { const val SCALE = 0.72f }
}
