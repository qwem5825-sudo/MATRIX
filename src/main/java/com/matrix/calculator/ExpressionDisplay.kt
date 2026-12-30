package com.matrix.calculator

import android.graphics.Canvas
import android.graphics.Paint
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ReplacementSpan

/** LCD formatting and live fraction spans; source text remains unchanged for parsing/cursor editing. */
object ExpressionDisplay {
    private val superscript = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻', '−' to '⁻'
    )

    private val plainFraction = Regex("""(?<![A-Za-z0-9.])([0-9]+(?:[.][0-9]+)?)/([0-9]+(?:[.][0-9]+)?)(?![A-Za-z0-9.])""")
    private val groupedFraction = Regex("""\(([0-9]+(?:[.][0-9]+)?)\)/\(([0-9]+(?:[.][0-9]+)?)\)""")

    fun pretty(source: String): String {
        val normalized = source
            .replace("sqrt(", "√(")
            .replace(Regex("(?i)(?<![A-Za-z])pi(?![A-Za-z])"), "π")
            .replace("*", "×")
            .replace("-", "−")
        val grouped = groupedFraction.replace(normalized) { "${it.groupValues[1]}⁄${it.groupValues[2]}" }
        val fractions = plainFraction.replace(grouped) { "${it.groupValues[1]}⁄${it.groupValues[2]}" }
        val division = fractions.replace("/", "÷")
        return Regex("""\^\(([^()]*)\)""").replace(division) { match ->
            val exponent = match.groupValues[1]
            if (exponent.isNotEmpty() && exponent.all { it in superscript }) {
                exponent.map { superscript.getValue(it) }.joinToString("")
            } else "^($exponent)"
        }
    }

    /** Apply spans directly to the editable buffer without changing its characters or cursor offsets. */
    fun applyEditableFractions(editable: Spannable) {
        editable.getSpans(0, editable.length, StackedFractionSpan::class.java).forEach(editable::removeSpan)
        val source = editable.toString()
        groupedFraction.findAll(source).forEach { match ->
            editable.setSpan(StackedFractionSpan(), match.range.first, match.range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        plainFraction.findAll(source).forEach { match ->
            // Parenthesized fractions are already covered as one complete visual unit.
            if (!groupedFraction.containsMatchIn(match.value)) {
                editable.setSpan(StackedFractionSpan(), match.range.first, match.range.last + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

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

/** Draw numerator and denominator as a compact stacked fraction. */
private class StackedFractionSpan : ReplacementSpan() {
    private fun parts(text: CharSequence, start: Int, end: Int): Pair<String, String>? {
        val raw = text.subSequence(start, end).toString()
        val match = Regex("""\(?([0-9]+(?:[.][0-9]+)?)\)?/\(?([0-9]+(?:[.][0-9]+)?)\)?""").matchEntire(raw)
            ?: Regex("""([0-9]+(?:[.][0-9]+)?)⁄([0-9]+(?:[.][0-9]+)?)""").matchEntire(raw)
            ?: return null
        return match.groupValues[1] to match.groupValues[2]
    }

    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
        val values = parts(text, start, end) ?: return paint.measureText(text, start, end).toInt()
        val p = Paint(paint).apply { textSize = paint.textSize * SCALE }
        fm?.let {
            val extra = (paint.textSize * 0.78f).toInt()
            it.ascent = minOf(it.ascent, -extra)
            it.descent = maxOf(it.descent, extra / 2)
            it.top = minOf(it.top, it.ascent)
            it.bottom = maxOf(it.bottom, it.descent)
        }
        return maxOf(p.measureText(values.first), p.measureText(values.second)).toInt() + (paint.textSize * 0.22f).toInt()
    }

    override fun draw(canvas: Canvas, text: CharSequence, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
        val values = parts(text, start, end) ?: return
        val width = getSize(paint, text, start, end, null).toFloat()
        val p = Paint(paint).apply { textSize = paint.textSize * SCALE; textAlign = Paint.Align.CENTER }
        val center = x + width / 2f
        val barY = y + paint.textSize * 0.20f
        canvas.drawText(values.first, center, y - paint.textSize * 0.12f, p)
        canvas.drawLine(x + 1f, barY, x + width - 1f, barY,
            Paint(paint).apply { strokeWidth = maxOf(1f, paint.textSize / 18f) })
        canvas.drawText(values.second, center, y + paint.textSize * 0.84f, p)
    }

    private companion object { const val SCALE = 0.72f }
}
