package com.matrix.calculator

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.roundToLong

class MainActivity : Activity() {
    private val gold = Color.rgb(215, 177, 92)
    private val backgroundColor = Color.rgb(12, 14, 18)
    private val panel = Color.rgb(25, 28, 34)
    private val lcdInk = Color.rgb(25, 35, 27)

    private lateinit var inputField: EditText
    private lateinit var expressionPreview: TextView
    private lateinit var result: TextView
    private lateinit var modeLabel: TextView

    private var input = ""
    private var answer = 0.0
    private var justEvaluated = false
    private var shiftEnabled = false
    private val memory = MemoryRegister()
    private var angleMode = CalculatorEngine.AngleMode.DEG
    private val formatter = DecimalFormat("0.##########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        val storedMemory = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
            .getString("memory", "0")?.toDoubleOrNull() ?: 0.0
        if (storedMemory.isFinite()) memory.set(storedMemory)
        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(10))
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "M A T R I X"
            setTextColor(gold)
            textSize = 18f
            letterSpacing = .22f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(40), 1f))
        val solverButton = TextView(this).apply {
            text = "SOLVER"
            setTextColor(gold)
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener { showSolverHub() }
        }
        header.addView(solverButton, LinearLayout.LayoutParams(-2, dp(40)))
        val historyButton = TextView(this).apply {
            text = "HISTORY  ↗"
            setTextColor(gold)
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(8), dp(8))
            setOnClickListener { showHistory() }
        }
        header.addView(historyButton, LinearLayout.LayoutParams(-2, dp(40)))
        root.addView(header)

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(Color.rgb(205, 211, 190), Color.rgb(75, 87, 67))
            elevation = dp(5).toFloat()
        }
        modeLabel = TextView(this).apply {
            text = "DEG   •   SCIENTIFIC   •   MATRIX"
            textSize = 10f
            setTextColor(Color.rgb(65, 75, 58))
            typeface = Typeface.MONOSPACE
            gravity = Gravity.END
        }
        expressionPreview = TextView(this).apply {
            text = " "
            textSize = 15f
            setTextColor(Color.rgb(62, 75, 55))
            typeface = Typeface.MONOSPACE
            gravity = Gravity.END
            maxLines = 2
        }
        inputField = EditText(this).apply {
            setTextColor(lcdInk)
            setHintTextColor(Color.rgb(92, 103, 82))
            textSize = 23f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setSingleLine(true)
            hint = "0"
            setPadding(0, dp(4), 0, dp(4))
            background = null
            showSoftInputOnFocus = false
            isFocusable = true
            isFocusableInTouchMode = true
            setText(input)
            setSelection(input.length)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    input = s?.toString().orEmpty()
                    expressionPreview.text = ExpressionDisplay.pretty(input).ifBlank { " " }
                    if (input.isNotEmpty()) justEvaluated = false
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        result = TextView(this).apply {
            text = "0"
            textSize = 34f
            setTextColor(lcdInk)
            gravity = Gravity.END
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            maxLines = 1
        }
        screen.addView(modeLabel, LinearLayout.LayoutParams(-1, dp(22)))
        screen.addView(expressionPreview, LinearLayout.LayoutParams(-1, dp(28)))
        screen.addView(inputField, LinearLayout.LayoutParams(-1, dp(48)))
        screen.addView(result, LinearLayout.LayoutParams(-1, dp(52)))
        root.addView(screen, LinearLayout.LayoutParams(-1, 0, 1.0f))

        val memoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("MC", "MR", "M+", "M-").forEach { command ->
            val memoryButton = TextView(this).apply {
                text = command
                gravity = Gravity.CENTER
                textSize = 11f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(gold)
                background = rounded(Color.rgb(43, 37, 27), Color.rgb(91, 73, 43))
                setOnClickListener {
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    when (command) {
                        "MC" -> memory.clear()
                        "MR" -> {
                            val recalled = formatter.format(memory.value)
                            if (justEvaluated) {
                                replaceInput(recalled, recalled.length)
                                justEvaluated = false
                            } else insertText(recalled)
                        }
                        "M+" -> memory.add(answer)
                        "M-" -> memory.subtract(answer)
                    }
                    persistMemory()
                    refreshDisplay()
                }
            }
            memoryRow.addView(memoryButton, LinearLayout.LayoutParams(0, dp(34), 1f).apply {
                setMargins(dp(3), dp(2), dp(3), dp(2))
            })
        }
        root.addView(memoryRow, LinearLayout.LayoutParams(-1, dp(38)))

        val keys = listOf(
            listOf("SHIFT", "◀", "▶", "DEL", "AC"),
            listOf("sin", "cos", "tan", "√", "x²"),
            listOf("ln", "log", "1/x", "a b/c", "π"),
            listOf("7", "8", "9", "×", "÷"),
            listOf("4", "5", "6", "+", "−"),
            listOf("1", "2", "3", "(", ")"),
            listOf("±", "0", ".", "Ans", "DEG", "=")
        )
        keys.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { key ->
                val isCommand = key in listOf("=", "AC", "DEL", "SHIFT", "DEG")
                val button = Button(this).apply {
                    text = key
                    isAllCaps = false
                    textSize = when {
                        key.length > 4 -> 10f
                        key.length > 2 -> 12f
                        else -> 15f
                    }
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = 0
                    minimumHeight = 0
                    setPadding(dp(1), 0, dp(1), 0)
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setTextColor(if (key == "=") Color.BLACK else if (isCommand) gold else Color.rgb(238, 231, 211))
                    setBackground(rounded(
                        if (key == "=") gold else if (isCommand) Color.rgb(66, 53, 34) else panel,
                        if (key == "=") Color.rgb(242, 214, 145) else Color.rgb(54, 57, 62)
                    ))
                    elevation = dp(3).toFloat()
                    setOnClickListener {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onKey(key)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                }
                line.addView(button, lp)
            }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(54)))
        }

        val footer = TextView(this).apply {
            text = "LOCAL ENGINE  •  OFFLINE  •  ${angleMode.name}"
            setTextColor(gold)
            textSize = 9f
            letterSpacing = .1f
            gravity = Gravity.CENTER
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(20)))
        setContentView(root)
        refreshDisplay()
    }

    private fun rounded(fill: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(11).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun onKey(key: String) {
        val shifted = shiftEnabled
        if (key != "SHIFT") shiftEnabled = false
        when (key) {
            "AC" -> {
                replaceInput("", 0)
                result.text = "0"
                justEvaluated = false
            }
            "DEL" -> deleteAtCursor()
            "◀" -> moveCursor(-1)
            "▶" -> moveCursor(1)
            "SHIFT" -> shiftEnabled = !shiftEnabled
            "DEG" -> angleMode = if (angleMode == CalculatorEngine.AngleMode.DEG)
                CalculatorEngine.AngleMode.RAD else CalculatorEngine.AngleMode.DEG
            "=" -> calculate()
            "Ans" -> {
                val recalled = formatter.format(answer)
                if (justEvaluated) {
                    replaceInput(recalled, recalled.length)
                    justEvaluated = false
                } else insertText(recalled)
            }
            "sin", "cos", "tan", "ln", "log" -> {
                val function = if (shifted) mapOf(
                    "sin" to "asin", "cos" to "acos", "tan" to "atan",
                    "ln" to "exp", "log" to "log"
                )[key] ?: key else key
                insertTemplate("$function()", function.length + 1)
            }
            "√" -> {
                if (shifted) insertTemplate("cbrt()", 5) else insertTemplate("sqrt()", 5)
            }
            "x²" -> if (shifted) insertTemplate("^(3)", 2) else insertTemplate("^()", 2)
            "1/x" -> insertTemplate("1/()", 3)
            "a b/c" -> insertTemplate("0 0/0", 2)
            "π" -> insertText(if (shifted) "e" else "pi")
            "×" -> insertText("*")
            "÷" -> insertText("/")
            "−" -> insertText("-")
            "±" -> toggleSignAtCursor()
            else -> insertText(key)
        }
        refreshDisplay()
    }

    private fun insertText(value: String) = insertTemplate(value, value.length)

    private fun insertTemplate(template: String, cursorOffset: Int) {
        if (justEvaluated) {
            val first = template.firstOrNull()
            if (first != null && first in listOf('+', '-', '*', '/', '^')) {
                val previousAnswer = formatter.format(answer)
                replaceInput(previousAnswer, previousAnswer.length)
            } else if (first?.let { it.isDigit() || it == '.' || it.isLetter() } == true) {
                replaceInput("", 0)
            }
            justEvaluated = false
        }
        val start = inputField.selectionStart.coerceAtLeast(0).coerceAtMost(input.length)
        val end = inputField.selectionEnd.coerceAtLeast(start).coerceAtMost(input.length)
        val updated = input.substring(0, start) + template + input.substring(end)
        replaceInput(updated, start + cursorOffset)
    }

    private fun replaceInput(value: String, cursor: Int) {
        inputField.setText(value)
        inputField.setSelection(cursor.coerceIn(0, value.length))
        input = value
        expressionPreview.text = ExpressionDisplay.pretty(value).ifBlank { " " }
    }

    private fun deleteAtCursor() {
        val start = inputField.selectionStart.coerceAtLeast(0)
        val end = inputField.selectionEnd.coerceAtLeast(start)
        when {
            start != end -> replaceInput(input.removeRange(start, end), start)
            start > 0 -> replaceInput(input.removeRange(start - 1, start), start - 1)
        }
    }

    private fun moveCursor(direction: Int) {
        val position = inputField.selectionStart.coerceAtLeast(0)
        val next = (position + direction).coerceIn(0, input.length)
        inputField.setSelection(next)
        inputField.requestFocus()
    }

    private fun calculate() {
        try {
            val value = CalculatorEngine.evaluate(input, angleMode)
            answer = value
            result.text = formatResult(value)
            justEvaluated = true
            saveHistory(input, result.text.toString())
        } catch (error: Exception) {
            result.text = "Math Error"
            modeLabel.text = error.message ?: "Check expression"
        }
    }

    private fun formatResult(value: Double): String {
        if (abs(value) < 1e12) {
            val rational = rationalString(value)
            if (rational != null) return rational
        }
        return formatter.format(value)
    }

    private fun rationalString(value: Double): String? {
        for (denominator in 1L..10000L) {
            val numerator = (value * denominator).roundToLong()
            val candidate = numerator.toDouble() / denominator
            if (abs(candidate - value) <= 1e-10 * maxOf(1.0, abs(value))) {
                if (denominator == 1L) return numerator.toString()
                val sign = if (numerator < 0L) "-" else ""
                val magnitude = kotlin.math.abs(numerator)
                val whole = magnitude / denominator
                val remainder = magnitude % denominator
                return if (whole == 0L) "$sign$remainder/$denominator"
                else if (remainder == 0L) "$sign$whole"
                else "$sign$whole $remainder/$denominator"
            }
        }
        return null
    }

    private fun saveHistory(expression: String, output: String) {
        if (expression.isBlank()) return
        val prefs = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
        val old = prefs.getString("history", "").orEmpty()
            .lineSequence().filter { it.isNotBlank() }.toList()
        val entry = expression.replace("\n", " ") + "\t" + output.replace("\n", " ")
        val updated = (listOf(entry) + old.filterNot { it == entry }).take(30)
        prefs.edit().putString("history", updated.joinToString("\n")).apply()
    }

    private fun showHistory() {
        val prefs = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
        val entries = prefs.getString("history", "").orEmpty()
            .lineSequence().filter { it.contains("\t") }.toList()
        if (entries.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Calculation history")
                .setMessage("No calculations saved yet.")
                .setPositiveButton("OK", null).show()
            return
        }
        val labels = entries.map { entry ->
            val parts = entry.split("\t", limit = 2)
            "${parts[0]}   =   ${parts.getOrElse(1) { "" }}"
        }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Calculation history")
            .setItems(labels) { _, which ->
                val parts = entries[which].split("\t", limit = 2)
                replaceInput(parts[0], parts[0].length)
                result.text = parts.getOrElse(1) { "0" }
                justEvaluated = true
            }
            .setNegativeButton("Close", null)
            .setNeutralButton("Clear") { _, _ ->
                prefs.edit().remove("history").apply()
            }
            .show()
    }

    private fun toggleSignAtCursor() {
        if (justEvaluated) {
            val toggledAnswer = formatResult(-answer)
            replaceInput(toggledAnswer, toggledAnswer.length)
            justEvaluated = false
            return
        }
        val start = inputField.selectionStart.coerceIn(0, input.length)
        val end = inputField.selectionEnd.coerceIn(start, input.length)
        if (start != end) {
            val selected = input.substring(start, end)
            val replacement = if (selected.startsWith("-")) selected.drop(1) else "-$selected"
            replaceInput(input.substring(0, start) + replacement + input.substring(end),
                start + replacement.length)
            return
        }
        var left = start
        while (left > 0 && (input[left - 1].isDigit() || input[left - 1] == '.')) left--
        var right = start
        while (right < input.length && (input[right].isDigit() || input[right] == '.')) right++
        if (left == right) {
            insertText("-")
            return
        }
        val hasUnaryMinus = left > 0 && input[left - 1] == '-' &&
            (left - 1 == 0 || input[left - 2] in "+-*/^(")
        if (hasUnaryMinus) replaceInput(input.removeRange(left - 1, left), start - 1)
        else replaceInput(input.substring(0, left) + "-" + input.substring(left), start + 1)
    }

    private fun showSolverHub() {
        val tools = arrayOf(
            "Linear equation  •  ax + b = 0",
            "Quadratic equation  •  ax² + bx + c = 0",
            "2 × 2 linear system",
            "Linear inequality",
            "Polynomial real roots (degree ≤ 9)",
            "Numerical derivative",
            "Numerical limit",
            "Definite integral"
        )
        AlertDialog.Builder(this)
            .setTitle("MATRIX SOLVER")
            .setItems(tools) { _, which ->
                when (which) {
                    0 -> showSolverForm("Linear equation", listOf("a", "b")) { v ->
                        when (val s = SolverEngine.solveLinear(v[0].toDouble(), v[1].toDouble())) {
                            is SolverEngine.LinearSolution.Unique -> "x = ${formatResult(s.x)}"
                            SolverEngine.LinearSolution.NoSolution -> "No solution"
                            SolverEngine.LinearSolution.InfiniteSolutions -> "Infinitely many solutions"
                        }
                    }
                    1 -> showSolverForm("Quadratic equation", listOf("a", "b", "c")) { v ->
                        when (val s = SolverEngine.solveQuadratic(v[0].toDouble(), v[1].toDouble(), v[2].toDouble())) {
                            is SolverEngine.QuadraticSolution.TwoReal -> "x₁ = ${formatResult(s.first)}\nx₂ = ${formatResult(s.second)}"
                            is SolverEngine.QuadraticSolution.OneReal -> "x = ${formatResult(s.value)}"
                            is SolverEngine.QuadraticSolution.TwoComplex -> "x = ${formatResult(s.realPart)} ± ${formatResult(s.imaginaryMagnitude)}i"
                            SolverEngine.QuadraticSolution.NoSolution -> "No real solution"
                            SolverEngine.QuadraticSolution.InfiniteSolutions -> "Infinitely many solutions"
                        }
                    }
                    2 -> showSolverForm("2 × 2 system", listOf("a (ax + by = e)", "b", "e", "c (cx + dy = f)", "d", "f")) { v ->
                        val s = SolverEngine.solveSystem2x2(
                            v[0].toDouble(), v[1].toDouble(), v[2].toDouble(),
                            v[3].toDouble(), v[4].toDouble(), v[5].toDouble()
                        ) ?: return@showSolverForm "No unique solution (dependent or inconsistent system)"
                        "x = ${formatResult(s.x)}\ny = ${formatResult(s.y)}"
                    }
                    3 -> showSolverForm("Linear inequality  •  ax + b relation 0", listOf("a", "b", "Relation: <, <=, >, >=")) { v ->
                        val interval = SolverEngine.solveLinearInequality(v[0].toDouble(), v[1].toDouble(), v[2].trim())
                            ?: return@showSolverForm "The inequality is false for every real number"
                        if (interval.lower == null && interval.upper == null) "Solution: all real numbers"
                        else if (interval.lower == null) "Solution: (-∞, ${formatResult(interval.upper ?: 0.0)}${if (interval.upperInclusive) "]" else ")"}"
                        else if (interval.upper == null) "Solution: ${if (interval.lowerInclusive) "[" else "("}${formatResult(interval.lower)}, ∞)"
                        else "Solution: ${if (interval.lowerInclusive) "[" else "("}${formatResult(interval.lower)}, ${formatResult(interval.upper)}${if (interval.upperInclusive) "]" else ")"}"
                    }
                    4 -> showSolverForm("Polynomial real roots", listOf("Coefficients, highest degree first (e.g. 1,-6,11,-6)")) { v ->
                        val coefficients = v[0].split(",").map { it.trim().toDouble() }
                        val roots = PolynomialSolver.realRoots(coefficients)
                        if (coefficients.all { it == 0.0 }) "Every real number is a root"
                        else if (roots.isEmpty()) "No real roots found" else roots.mapIndexed { i, x ->
                            "x${i + 1} = ${formatResult(x)}"
                        }.joinToString("\n")
                    }
                    5 -> showSolverForm("Numerical derivative", listOf("f(x), e.g. x^2", "Evaluate at x")) { v ->
                        val value = CalculusEngine.derivative(v[0], v[1].toDouble(), angleMode)
                        "f'(${v[1]}) ≈ ${formatResult(value)}"
                    }
                    6 -> showSolverForm("Numerical limit", listOf("f(x), e.g. (x^2-1)/(x-1)", "Approach x", "Direction: BOTH, LEFT, RIGHT")) { v ->
                        val direction = CalculusEngine.LimitDirection.valueOf(v[2].trim().uppercase())
                        val value = CalculusEngine.limit(v[0], v[1].toDouble(), direction, angleMode)
                        "Limit ≈ ${formatResult(value)}"
                    }
                    7 -> showSolverForm("Definite integral", listOf("f(x), e.g. x^2", "Lower bound", "Upper bound")) { v ->
                        val value = CalculusEngine.integrate(v[0], v[1].toDouble(), v[2].toDouble(), angleMode)
                        "∫ f(x) dx ≈ ${formatResult(value)}"
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showSolverForm(
        title: String,
        labels: List<String>,
        solve: (List<String>) -> String
    ) {
        val fields = mutableListOf<EditText>()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), dp(4))
        }
        labels.forEach { label ->
            val field = EditText(this).apply {
                hint = label
                setSingleLine(true)
                textSize = 15f
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                setPadding(dp(8), dp(8), dp(8), dp(8))
            }
            fields += field
            content.addView(field, LinearLayout.LayoutParams(-1, dp(52)))
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("SOLVE") { _, _ ->
                try {
                    val output = solve(fields.map { it.text.toString().trim() })
                    AlertDialog.Builder(this).setTitle("MATRIX • RESULT")
                        .setMessage(output).setPositiveButton("OK", null).show()
                } catch (error: Exception) {
                    AlertDialog.Builder(this).setTitle("Cannot solve")
                        .setMessage(error.message ?: "Check the entered values")
                        .setPositiveButton("OK", null).show()
                }
            }
            .show()
    }

    private fun persistMemory() {
        getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
            .edit().putString("memory", memory.value.toString()).apply()
    }

    private fun refreshDisplay() {
        val memoryIndicator = if (memory.value != 0.0) "   •   M" else ""
        modeLabel.text = "${if (shiftEnabled) "SHIFT  •  " else ""}${angleMode.name}   •   SCIENTIFIC$memoryIndicator"
        expressionPreview.text = ExpressionDisplay.pretty(input).ifBlank { " " }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
