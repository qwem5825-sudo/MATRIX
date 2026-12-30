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
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Toast
import kotlin.math.abs

class MainActivity : Activity() {
    // MATRIX uses a classic scientific-calculator shell and LCD-inspired display.
    private var gold = Color.rgb(38, 79, 125)
    private var backgroundColor = Color.rgb(218, 222, 226)
    private var panel = Color.rgb(239, 241, 243)
    private var lcdInk = Color.rgb(25, 35, 27)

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
    private var pendingCsv: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySavedTheme()
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        val storedMemory = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
            .getString("memory", "0")?.toDoubleOrNull() ?: 0.0
        if (storedMemory.isFinite()) memory.set(storedMemory)
        buildInterface()
    }

    private fun applySavedTheme() {
        when (getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE).getString("theme", "classic")) {
            "high-contrast" -> {
                gold = Color.rgb(255, 220, 90)
                backgroundColor = Color.BLACK
                panel = Color.rgb(20, 20, 20)
                lcdInk = Color.rgb(0, 0, 0)
            }
            "light" -> {
                gold = Color.rgb(78, 91, 108)
                backgroundColor = Color.rgb(244, 242, 235)
                panel = Color.rgb(229, 228, 221)
                lcdInk = Color.rgb(20, 30, 22)
            }
            else -> {
                gold = Color.rgb(38, 79, 125)
                backgroundColor = Color.rgb(218, 222, 226)
                panel = Color.rgb(239, 241, 243)
                lcdInk = Color.rgb(25, 35, 27)
            }
        }
    }

    private fun buildInterface() {
        val largeText = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE).getBoolean("large_text", false)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), statusBarInset(), dp(10), dp(6))
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "MATRIX  •  SCIENTIFIC"
            setTextColor(Color.rgb(48, 57, 68))
            textSize = 13f
            letterSpacing = .04f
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
        val toolsButton = TextView(this).apply {
            text = "TOOLS"
            setTextColor(gold)
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setOnClickListener { showToolsHub() }
        }
        header.addView(toolsButton, LinearLayout.LayoutParams(-2, dp(40)))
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
            setPadding(dp(11), dp(8), dp(11), dp(8))
            background = rounded(Color.rgb(198, 207, 183), Color.rgb(112, 124, 105))
            elevation = dp(2).toFloat()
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
            textSize = if (largeText) 27f else 23f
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
                    if (s is android.text.Spannable) ExpressionDisplay.applyEditableFractions(s)
                    expressionPreview.text = ExpressionDisplay.styled(input).ifBlank { " " }
                    if (input.isNotEmpty()) justEvaluated = false
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        result = TextView(this).apply {
            text = "0"
            textSize = if (largeText) 40f else 34f
            setTextColor(lcdInk)
            gravity = Gravity.END
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            maxLines = 1
        }
        screen.addView(modeLabel, LinearLayout.LayoutParams(-1, dp(22)))
        screen.addView(expressionPreview, LinearLayout.LayoutParams(-1, dp(28)))
        screen.addView(inputField, LinearLayout.LayoutParams(-1, dp(48)))
        screen.addView(result, LinearLayout.LayoutParams(-1, dp(52)))
        root.addView(screen, LinearLayout.LayoutParams(-1, dp(172)).apply {
            setMargins(dp(2), dp(2), dp(2), dp(4))
        })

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
                setTextColor(Color.rgb(45, 56, 68))
                background = rounded(Color.rgb(202, 207, 213), Color.rgb(151, 158, 166))
                setOnClickListener {
                    if (getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE).getBoolean("haptics", true)) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    when (command) {
                        "MC" -> memory.clear()
                        "MR" -> {
                            val recalled = CalculatorFormatter.format(memory.value)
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
            listOf("SHIFT", "◀", "▶", "MODE", "DEL", "AC"),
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
                val isCommand = key in listOf("=", "AC", "DEL", "SHIFT", "DEG", "MODE")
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
                    val keyFill = when (key) {
                        "=" -> Color.rgb(48, 91, 139)
                        "AC" -> Color.rgb(173, 69, 61)
                        "SHIFT", "DEL", "DEG", "MODE" -> Color.rgb(194, 202, 211)
                        else -> Color.rgb(247, 248, 249)
                    }
                    val keyInk = when (key) {
                        "=", "AC" -> Color.WHITE
                        "SHIFT", "DEL", "DEG", "MODE" -> Color.rgb(38, 52, 68)
                        else -> Color.rgb(34, 43, 53)
                    }
                    setTextColor(keyInk)
                    setBackground(rounded(keyFill, Color.rgb(151, 159, 168)))
                    elevation = dp(1).toFloat()
                    contentDescription = when (key) {
                        "a b/c" -> "Fraction"
                        "√" -> "Square root"
                        "x²" -> "Power"
                        "Ans" -> "Previous answer"
                        "◀" -> "Move cursor left"
                        "▶" -> "Move cursor right"
                        "DEG" -> "Angle unit"
                        "MODE" -> "Open numbered calculator mode menu"
                        else -> key
                    }
                    setOnClickListener {
                        if (getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
                                .getBoolean("haptics", true)) {
                            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        }
                        onKey(key)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                }
                line.addView(button, lp)
            }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(49)))
        }

        val footer = TextView(this).apply {
            text = "LOCAL ENGINE  •  OFFLINE  •  ${angleMode.name}"
            setTextColor(Color.rgb(69, 78, 89))
            textSize = 9f
            letterSpacing = .1f
            gravity = Gravity.CENTER
        }
        root.addView(footer, LinearLayout.LayoutParams(-1, dp(20)))
        val calculatorScroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(root)
        }
        setContentView(calculatorScroll)
        refreshDisplay()
    }

    private fun rounded(fill: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(6).toFloat()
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
            "MODE" -> showModeMenu()
            "DEG" -> angleMode = if (angleMode == CalculatorEngine.AngleMode.DEG)
                CalculatorEngine.AngleMode.RAD else CalculatorEngine.AngleMode.DEG
            "=" -> calculate()
            "Ans" -> {
                val recalled = CalculatorFormatter.format(answer)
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
            "a b/c" -> insertTemplate("()/()", 1)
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
                val previousAnswer = CalculatorFormatter.format(answer)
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
        expressionPreview.text = ExpressionDisplay.styled(value).ifBlank { " " }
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

    private fun formatResult(value: Double): String = CalculatorFormatter.format(value)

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

    /**
     * Numbered operating-mode menu inspired by classic scientific calculators.
     * Selecting a numbered row immediately opens that mode's matching MATRIX tool.
     */
    private fun showModeMenu() {
        val modes = arrayOf(
            "1  COMP       • General calculation",
            "2  CMPLX      • Complex numbers",
            "3  STAT       • Statistics",
            "4  BASE-N     • Number systems",
            "5  EQN        • Equation solver",
            "6  MATRIX     • Matrices and vectors",
            "7  TABLE      • Function table",
            "8  GRAPH      • Function graph",
            "9  TOOLS      • Advanced tools"
        )
        AlertDialog.Builder(this)
            .setTitle("MODE  •  Select by number")
            .setItems(modes) { _, selected ->
                when (selected) {
                    0 -> {
                        modeLabel.text = "${angleMode.name}   •   COMP"
                        Toast.makeText(this, "COMP mode", Toast.LENGTH_SHORT).show()
                    }
                    1 -> showComplexHub()
                    2 -> showStatisticsHub()
                    3 -> showBaseHub()
                    4 -> showSolverHub()
                    5 -> showMatrixVectorHub()
                    6 -> showTableForm()
                    7 -> showGraphForm()
                    8 -> showToolsHub()
                }
                refreshDisplay()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun statusBarInset(): Int {
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        val systemInset = if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else dp(24)
        return systemInset + dp(4)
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

    private fun showToolsHub() {
        val categories = arrayOf("COMPLEX NUMBERS", "MATRICES & VECTORS", "BASE-N & BITWISE", "STATISTICS & PROBABILITY", "GRAPH PLOT & TRACE", "FUNCTION TABLE", "DATA SHEET", "EVERYDAY PROFESSIONAL TOOLS", "ENGINEERING & PHYSICS", "PERSONAL WORKFLOW", "SETTINGS & ACCESSIBILITY")
        AlertDialog.Builder(this).setTitle("MATRIX • ADVANCED TOOLS").setItems(categories) { _, which ->
            when (which) {
                0 -> showComplexHub()
                1 -> showMatrixVectorHub()
                2 -> showBaseHub()
                3 -> showStatisticsHub()
                4 -> showGraphForm()
                5 -> showTableForm()
                6 -> showDataSheet()
                7 -> showProfessionalToolsHub()
                8 -> showEngineeringHub()
                9 -> showPersonalWorkflowHub()
                10 -> showSettingsHub()
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showProfessionalToolsHub() {
        val options = arrayOf("Finance calculator", "Date and time", "Unit conversion", "Scientific constants", "Significant figures")
        AlertDialog.Builder(this).setTitle("EVERYDAY PROFESSIONAL TOOLS").setItems(options) { _, which ->
            when (which) {
                0 -> {
                    val finance = arrayOf("Simple interest", "Compound amount", "Loan payment")
                    AlertDialog.Builder(this).setTitle("FINANCE").setItems(finance) { _, operation ->
                        when (operation) {
                            0 -> showToolForm("Simple interest", listOf("Principal", "Annual rate (%)", "Years")) { v ->
                                val r = ProfessionalTools.simpleInterest(v[0].toDouble(), v[1].toDouble(), v[2].toDouble())
                                "Interest = ${formatResult(r.interest)}\nTotal = ${formatResult(r.total)}"
                            }
                            1 -> showToolForm("Compound amount", listOf("Principal", "Annual rate (%)", "Compounds per year", "Years")) { v ->
                                "Final amount = ${formatResult(ProfessionalTools.compoundAmount(v[0].toDouble(), v[1].toDouble(), v[2].toInt(), v[3].toDouble()))}"
                            }
                            2 -> showToolForm("Loan payment", listOf("Loan principal", "Annual rate (%)", "Number of monthly payments")) { v ->
                                "Monthly payment = ${formatResult(ProfessionalTools.monthlyLoanPayment(v[0].toDouble(), v[1].toDouble(), v[2].toInt()))}"
                            }
                        }
                    }.setNegativeButton("Close", null).show()
                }
                1 -> {
                    val dateOps = arrayOf("Days between dates", "Add days to date")
                    AlertDialog.Builder(this).setTitle("DATE & TIME").setItems(dateOps) { _, operation ->
                        if (operation == 0) showToolForm("Days between dates (YYYY-MM-DD)", listOf("Start date", "End date")) { v ->
                            "Difference = ${ProfessionalTools.daysBetween(v[0], v[1])} days"
                        } else showToolForm("Add days (YYYY-MM-DD)", listOf("Date", "Days to add")) { v ->
                            "Result = ${ProfessionalTools.addDays(v[0], v[1].toLong())}"
                        }
                    }.setNegativeButton("Close", null).show()
                }
                2 -> {
                    val categories = ProfessionalTools.unitCategories()
                    AlertDialog.Builder(this).setTitle("UNIT CONVERSION").setItems(categories.toTypedArray()) { _, categoryIndex ->
                        val category = categories[categoryIndex]
                        showToolForm(category, listOf("Value", "From unit", "To unit")) { v ->
                            "${v[0]} ${v[1]} = ${formatResult(ProfessionalTools.convertUnit(v[0].toDouble(), category, v[1], v[2]))} ${v[2]}"
                        }
                    }.setNegativeButton("Close", null).show()
                }
                3 -> {
                    val constants = ProfessionalTools.constants()
                    AlertDialog.Builder(this).setTitle("SCIENTIFIC CONSTANTS").setItems(constants.map { it.first }.toTypedArray()) { _, index ->
                        val item = constants[index]
                        AlertDialog.Builder(this).setTitle(item.first).setMessage("${item.second}\n${item.third}")
                            .setPositiveButton("OK", null).show()
                    }.setNegativeButton("Close", null).show()
                }
                4 -> showToolForm("Significant figures", listOf("Number", "Significant figures (1–15)")) { v ->
                    "Rounded = ${ProfessionalTools.roundSignificant(v[0], v[1].toInt())}"
                }
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showEngineeringHub() {
        val options = arrayOf(
            "Ohm's law (solve one unknown)", "Electrical power", "Parallel resistance",
            "Kinematics (constant acceleration)", "Newton's second law", "Work",
            "Kinetic energy", "Gravitational potential energy", "Circle", "Sphere",
            "Cylinder", "Triangle area", "Capacitor charge & energy", "Capacitors in parallel", "Capacitors in series", "RC time constant"
        )
        AlertDialog.Builder(this).setTitle("ENGINEERING & PHYSICS").setItems(options) { _, which ->
            when (which) {
                0 -> showToolForm("OHM'S LAW • enter two values; leave one blank", listOf("Voltage V (volts)", "Current I (amps)", "Resistance R (ohms)")) { v ->
                    val r = EngineeringPhysics.ohmsLaw(v[0].toDoubleOrNull(), v[1].toDoubleOrNull(), v[2].toDoubleOrNull())
                    "Voltage = ${formatResult(r.voltage)} V\nCurrent = ${formatResult(r.current)} A\nResistance = ${formatResult(r.resistance)} Ω"
                }
                1 -> showToolForm("Electrical power", listOf("Voltage (V)", "Current (A)")) { v ->
                    "P = ${formatResult(EngineeringPhysics.electricalPower(v[0].toDouble(), v[1].toDouble()))} W"
                }
                2 -> showToolForm("Parallel resistors", listOf("Resistances in ohms (comma separated)")) { v ->
                    val values = v[0].split(",").map { it.trim().toDouble() }
                    "Rₚ = ${formatResult(EngineeringPhysics.parallelResistance(*values.toDoubleArray()))} Ω"
                }
                3 -> showToolForm("Kinematics • SI units", listOf("Initial velocity u (m/s)", "Acceleration a (m/s²)", "Time t (s)")) { v ->
                    val r = EngineeringPhysics.kinematics(v[0].toDouble(), v[1].toDouble(), v[2].toDouble())
                    "Displacement s = ${formatResult(r.displacement)} m\nFinal velocity v = ${formatResult(r.finalVelocity)} m/s"
                }
                4 -> showToolForm("Newton's second law", listOf("Mass (kg)", "Acceleration (m/s²)")) { v ->
                    "Force F = ${formatResult(EngineeringPhysics.force(v[0].toDouble(), v[1].toDouble()))} N"
                }
                5 -> showToolForm("Mechanical work", listOf("Force (N)", "Displacement (m)", "Angle to displacement (degrees, default 0)")) { v ->
                    val angle = v[2].ifBlank { "0" }.toDouble()
                    "Work W = ${formatResult(EngineeringPhysics.work(v[0].toDouble(), v[1].toDouble(), angle))} J"
                }
                6 -> showToolForm("Kinetic energy", listOf("Mass (kg)", "Velocity (m/s)")) { v ->
                    "KE = ${formatResult(EngineeringPhysics.kineticEnergy(v[0].toDouble(), v[1].toDouble()))} J"
                }
                7 -> showToolForm("Gravitational potential energy", listOf("Mass (kg)", "Height (m)", "Gravity (m/s², default 9.80665)")) { v ->
                    val g = v[2].ifBlank { "9.80665" }.toDouble()
                    "PE = ${formatResult(EngineeringPhysics.potentialEnergy(v[0].toDouble(), v[1].toDouble(), g))} J"
                }
                8 -> showToolForm("Circle geometry", listOf("Radius (m)")) { v ->
                    val r = EngineeringPhysics.circle(v[0].toDouble())
                    "Circumference = ${formatResult(r.first)} m\nArea = ${formatResult(r.second)} m²"
                }
                9 -> showToolForm("Sphere geometry", listOf("Radius (m)")) { v ->
                    val r = EngineeringPhysics.sphere(v[0].toDouble())
                    "Surface area = ${formatResult(r.first)} m²\nVolume = ${formatResult(r.second)} m³"
                }
                10 -> showToolForm("Cylinder geometry", listOf("Radius (m)", "Height (m)")) { v ->
                    val r = EngineeringPhysics.cylinder(v[0].toDouble(), v[1].toDouble())
                    "Total surface area = ${formatResult(r.first)} m²\nVolume = ${formatResult(r.second)} m³"
                }
                11 -> showToolForm("Triangle area", listOf("Base (m)", "Perpendicular height (m)")) { v ->
                    "Area = ${formatResult(EngineeringPhysics.triangleArea(v[0].toDouble(), v[1].toDouble()))} m²"
                }
                12 -> showToolForm("Capacitor • SI units", listOf("Capacitance (farads)", "Voltage (volts)")) { v ->
                    val c = v[0].toDouble(); val voltage = v[1].toDouble()
                    "Charge Q = ${formatResult(EngineeringPhysics.capacitorCharge(c, voltage))} C\nEnergy E = ${formatResult(EngineeringPhysics.capacitorEnergy(c, voltage))} J"
                }
                13 -> showToolForm("Capacitors in parallel • farads", listOf("Capacitances (comma separated)")) { v ->
                    val values = v[0].split(",").map { it.trim().toDouble() }
                    "Cₚ = ${formatResult(EngineeringPhysics.capacitorsParallel(*values.toDoubleArray()))} F"
                }
                14 -> showToolForm("Capacitors in series • farads", listOf("Capacitances (comma separated)")) { v ->
                    val values = v[0].split(",").map { it.trim().toDouble() }
                    "Cₛ = ${formatResult(EngineeringPhysics.capacitorsSeries(*values.toDoubleArray()))} F"
                }
                15 -> showToolForm("RC time constant", listOf("Resistance (ohms)", "Capacitance (farads)")) { v ->
                    "τ = ${formatResult(EngineeringPhysics.rcTimeConstant(v[0].toDouble(), v[1].toDouble()))} s"
                }
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showPersonalWorkflowHub() {
        val options = arrayOf("Named registers • save current answer", "Recall named register", "Delete named register", "Persistent calculation history")
        AlertDialog.Builder(this).setTitle("PERSONAL WORKFLOW").setItems(options) { _, which ->
            val prefs = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
            val registers = prefs.getString("named_registers", "").orEmpty()
                .lineSequence().filter { it.contains("\t") }.mapNotNull { line ->
                    val p = line.split("\t", limit = 2)
                    p.getOrNull(0)?.let { name -> name to p.getOrNull(1).orEmpty().toDoubleOrNull() }
                }.filter { it.second != null }.associate { it.first to it.second!! }.toMutableMap()
            when (which) {
                0 -> showToolForm("Save current answer as a named register", listOf("Register name")) { v ->
                    val name = PersonalWorkflow.normalizeRegisterName(v[0])
                    PersonalWorkflow.validateRegisterValue(answer)
                    require(registers.containsKey(name) || registers.size < PersonalWorkflow.MAX_NAMED_REGISTERS) {
                        "At most ${PersonalWorkflow.MAX_NAMED_REGISTERS} named registers are supported"
                    }
                    registers[name] = answer
                    prefs.edit().putString("named_registers", registers.entries.joinToString("\n") { "${it.key}\t${it.value}" }).apply()
                    "Saved ${name} = ${formatResult(answer)}"
                }
                1 -> {
                    if (registers.isEmpty()) Toast.makeText(this, "No named registers saved", Toast.LENGTH_SHORT).show()
                    else AlertDialog.Builder(this).setTitle("RECALL REGISTER").setItems(registers.keys.toTypedArray()) { _, index ->
                        val entry = registers.entries.elementAt(index)
                        val value = formatResult(entry.value)
                        replaceInput(value, value.length)
                        Toast.makeText(this, "${entry.key} recalled", Toast.LENGTH_SHORT).show()
                    }.setNegativeButton("Close", null).show()
                }
                2 -> {
                    if (registers.isEmpty()) Toast.makeText(this, "No named registers saved", Toast.LENGTH_SHORT).show()
                    else AlertDialog.Builder(this).setTitle("DELETE REGISTER").setItems(registers.keys.toTypedArray()) { _, index ->
                        val key = registers.keys.elementAt(index)
                        registers.remove(key)
                        prefs.edit().putString("named_registers", registers.entries.joinToString("\n") { "${it.key}\t${it.value}" }).apply()
                    }.setNegativeButton("Close", null).show()
                }
                3 -> showHistory()
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showSettingsHub() {
        val prefs = getSharedPreferences("matrix_calculator", Context.MODE_PRIVATE)
        val options = arrayOf(
            "Theme: ${prefs.getString("theme", "classic")}",
            "Key haptics: ${if (prefs.getBoolean("haptics", true)) "ON" else "OFF"}",
            "Large text: ${if (prefs.getBoolean("large_text", false)) "ON" else "OFF"}",
            "Clear named registers",
            "About / offline and privacy"
        )
        AlertDialog.Builder(this).setTitle("SETTINGS & ACCESSIBILITY").setItems(options) { _, which ->
            when (which) {
                0 -> {
                    val themes = arrayOf("classic", "high-contrast", "light")
                    AlertDialog.Builder(this).setTitle("Choose theme").setSingleChoiceItems(themes, themes.indexOf(prefs.getString("theme", "classic")).coerceAtLeast(0)) { dialog, index ->
                        prefs.edit().putString("theme", themes[index]).apply()
                        dialog.dismiss()
                        Toast.makeText(this, "Theme saved. Reopen MATRIX to apply it.", Toast.LENGTH_LONG).show()
                    }.setNegativeButton("Cancel", null).show()
                }
                1 -> {
                    val enabled = !prefs.getBoolean("haptics", true)
                    prefs.edit().putBoolean("haptics", enabled).apply()
                    Toast.makeText(this, "Key haptics ${if (enabled) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
                }
                2 -> {
                    val enabled = !prefs.getBoolean("large_text", false)
                    prefs.edit().putBoolean("large_text", enabled).apply()
                    Toast.makeText(this, "Large text ${if (enabled) "enabled" else "disabled"}. Reopen MATRIX to apply.", Toast.LENGTH_LONG).show()
                }
                3 -> AlertDialog.Builder(this).setTitle("Clear named registers?")
                    .setMessage("This does not clear calculation history or the calculator's M memory.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Clear") { _, _ -> prefs.edit().remove("named_registers").apply() }.show()
                4 -> AlertDialog.Builder(this).setTitle("MATRIX • Offline calculator")
                    .setMessage("Calculations and saved registers are stored locally on this device. The application manifest requests no INTERNET permission. History and registers can be cleared from the app. Accessibility follows Android system accessibility services; all calculator operations remain available without a network connection.")
                    .setPositiveButton("OK", null).show()
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showComplexHub() {
        val operations = arrayOf("Add", "Subtract", "Multiply", "Divide", "Conjugate A", "Magnitude A", "Integer power A")
        AlertDialog.Builder(this).setTitle("COMPLEX NUMBER LAB").setItems(operations) { _, which ->
            val labels = if (which <= 3) listOf("A real", "A imaginary", "B real", "B imaginary")
                else if (which == 6) listOf("A real", "A imaginary", "Integer exponent")
                else listOf("A real", "A imaginary")
            showToolForm("Complex • ${operations[which]}", labels) { v ->
                val a = ComplexNumber(v[0].toDouble(), v[1].toDouble())
                val output = when (which) {
                    0 -> a + ComplexNumber(v[2].toDouble(), v[3].toDouble())
                    1 -> a - ComplexNumber(v[2].toDouble(), v[3].toDouble())
                    2 -> a * ComplexNumber(v[2].toDouble(), v[3].toDouble())
                    3 -> a / ComplexNumber(v[2].toDouble(), v[3].toDouble())
                    4 -> a.conjugate()
                    5 -> return@showToolForm "Magnitude = ${formatResult(a.magnitude())}"
                    else -> a.pow(v[2].toInt())
                }
                "Result = $output\n|z| = ${formatResult(output.magnitude())}\narg(z) = ${formatResult(output.argumentRadians())} rad"
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showMatrixVectorHub() {
        val options = arrayOf("Matrix addition", "Matrix subtraction", "Matrix multiplication", "Matrix determinant", "Matrix inverse", "Matrix transpose", "Vector magnitude", "Vector dot product", "Vector cross product", "Vector angle")
        AlertDialog.Builder(this).setTitle("MATRIX & VECTOR LAB").setItems(options) { _, which ->
            when (which) {
                0, 1, 2 -> showToolForm("Matrix operation", listOf("Matrix A (e.g. 1,2;3,4)", "Matrix B (e.g. 5,6;7,8)")) { v ->
                    val a = NumericMatrix.parse(v[0]); val b = NumericMatrix.parse(v[1])
                    val answer = when (which) { 0 -> a + b; 1 -> a - b; else -> a * b }
                    answer.rows.joinToString("\n") { row -> row.joinToString("   ") { formatResult(it) } }
                }
                3 -> showToolForm("Matrix determinant", listOf("Matrix A (rows separated by ;, columns by commas)")) { v ->
                    "det(A) = ${formatResult(NumericMatrix.parse(v[0]).determinant())}"
                }
                4 -> showToolForm("Matrix inverse", listOf("Matrix A (e.g. 1,2;3,4)")) { v ->
                    NumericMatrix.parse(v[0]).inverse().rows.joinToString("\n") { row -> row.joinToString("   ") { formatResult(it) } }
                }
                5 -> showToolForm("Matrix transpose", listOf("Matrix A (e.g. 1,2;3,4)")) { v ->
                    NumericMatrix.parse(v[0]).transpose().rows.joinToString("\n") { row -> row.joinToString("   ") { formatResult(it) } }
                }
                6 -> showToolForm("Vector magnitude", listOf("Components (e.g. 3,4,5)")) { v ->
                    "|A| = ${formatResult(VectorEngine.magnitude(VectorEngine.parse(v[0])))}"
                }
                7 -> showToolForm("Vector dot product", listOf("Vector A", "Vector B")) { v ->
                    "A · B = ${formatResult(VectorEngine.dot(VectorEngine.parse(v[0]), VectorEngine.parse(v[1])))}"
                }
                8 -> showToolForm("Vector cross product", listOf("3D vector A", "3D vector B")) { v ->
                    "A × B = ${VectorEngine.cross(VectorEngine.parse(v[0]), VectorEngine.parse(v[1])).joinToString(", ") { formatResult(it) }}"
                }
                9 -> showToolForm("Vector angle", listOf("Vector A", "Vector B")) { v ->
                    "θ = ${formatResult(VectorEngine.angleDegrees(VectorEngine.parse(v[0]), VectorEngine.parse(v[1])))}°"
                }
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showBaseHub() {
        val options = arrayOf("Base conversion", "Bitwise operation")
        AlertDialog.Builder(this).setTitle("BASE-N CONVERTER").setItems(options) { _, which ->
            if (which == 0) showToolForm("Convert integer base", listOf("Value", "Source base (2–36)", "Target base (2–36)")) { v ->
                val converted = NumberBaseEngine.convert(v[0], v[1].toInt(), v[2].toInt())
                "Result = $converted\nBinary = ${NumberBaseEngine.convert(v[0], v[1].toInt(), 2)}\nDecimal = ${NumberBaseEngine.convert(v[0], v[1].toInt(), 10)}\nHex = ${NumberBaseEngine.convert(v[0], v[1].toInt(), 16)}"
            } else showToolForm("Bitwise calculator", listOf("A", "B / shift amount", "Input base (2–36)", "Operation: AND, OR, XOR, NOT, SHL, SHR", "NOT width (bits, default 32)")) { v ->
                val width = v[4].ifBlank { "32" }.toInt()
                val value = NumberBaseEngine.bitwise(v[0], v[1], v[2].toInt(), v[3], width)
                "Decimal = $value\nBinary = ${value.toString(2)}\nHex = ${value.toString(16).uppercase()}"
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showStatisticsHub() {
        val options = arrayOf("Descriptive statistics", "Linear regression", "Combinations nCr", "Permutations nPr", "Binomial probability", "Binomial cumulative P(X ≤ k)", "Poisson probability", "Normal distribution CDF / PDF")
        AlertDialog.Builder(this).setTitle("STATISTICS & PROBABILITY").setItems(options) { _, which ->
            when (which) {
                0 -> showToolForm("Data list • comma separated", listOf("Values (e.g. 2,4,4,6,8)")) { v ->
                    val s = StatisticsEngine.summarize(StatisticsEngine.parseList(v[0]))
                    "n = ${s.count}\nΣx = ${formatResult(s.sum)}\nMean = ${formatResult(s.mean)}\nMedian = ${formatResult(s.median)}\nMode = ${if (s.modes.isEmpty()) "none" else s.modes.joinToString()}\nMin / Max = ${formatResult(s.minimum)} / ${formatResult(s.maximum)}\nQ1 = ${formatResult(s.firstQuartile)}\nQ3 = ${formatResult(s.thirdQuartile)}\nPopulation variance = ${formatResult(s.populationVariance)}\nSample variance = ${if (s.sampleVariance.isNaN()) "undefined" else formatResult(s.sampleVariance)}\nPopulation σ = ${formatResult(s.populationStdDev)}\nSample s = ${if (s.sampleStdDev.isNaN()) "undefined" else formatResult(s.sampleStdDev)}"
                }
                1 -> showToolForm("Least-squares regression", listOf("X values", "Y values (paired, same count)")) { v ->
                    val r = StatisticsEngine.regression(StatisticsEngine.parseList(v[0]), StatisticsEngine.parseList(v[1]))
                    "y = ${formatResult(r.slope)}x + ${formatResult(r.intercept)}\nr = ${formatResult(r.correlation)}\nR² = ${formatResult(r.rSquared)}"
                }
                2 -> showToolForm("Combinations", listOf("n", "r")) { v -> "nCr = ${StatisticsEngine.combinations(v[0].toInt(), v[1].toInt())}" }
                3 -> showToolForm("Permutations", listOf("n", "r")) { v -> "nPr = ${StatisticsEngine.permutations(v[0].toInt(), v[1].toInt())}" }
                4 -> showToolForm("Binomial probability", listOf("Trials n", "Successes k", "Probability p (0–1)")) { v ->
                    "P(X = k) = ${formatResult(StatisticsEngine.binomialProbability(v[0].toInt(), v[1].toInt(), v[2].toDouble()))}"
                }
                5 -> showToolForm("Binomial cumulative probability", listOf("Trials n", "Maximum successes k", "Probability p")) { v ->
                    "P(X ≤ k) = ${formatResult(StatisticsEngine.binomialCdf(v[0].toInt(), v[1].toInt(), v[2].toDouble()))}"
                }
                6 -> showToolForm("Poisson distribution", listOf("Rate λ", "Events k")) { v ->
                    "P(X = k) = ${formatResult(StatisticsEngine.poissonProbability(v[0].toDouble(), v[1].toInt()))}"
                }
                7 -> showToolForm("Normal distribution", listOf("x", "Mean μ (default 0)", "Std dev σ (default 1)")) { v ->
                    val mean = v[1].ifBlank { "0" }.toDouble()
                    val sd = v[2].ifBlank { "1" }.toDouble()
                    "PDF = ${formatResult(StatisticsEngine.normalPdf(v[0].toDouble(), mean, sd))}\nCDF = ${formatResult(StatisticsEngine.normalCdf(v[0].toDouble(), mean, sd))}"
                }
            }
        }.setNegativeButton("Close", null).show()
    }

    private fun showGraphForm() {
        val labels = listOf("f(x), e.g. sin(x) or x^2-4", "X min (default -10)", "X max (default 10)", "Y min (default -10)", "Y max (default 10)")
        val fields = mutableListOf<EditText>()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(6), dp(20), dp(4))
        }
        labels.forEachIndexed { index, label ->
            val field = EditText(this).apply {
                hint = label
                setSingleLine(true)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                textSize = 14f
                if (index > 0) inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
                if (index > 0) setText(listOf("", "-10", "10", "-10", "10")[index])
            }
            fields += field
            content.addView(field, LinearLayout.LayoutParams(-1, dp(50)))
        }
        AlertDialog.Builder(this).setTitle("GRAPH • f(x)").setView(ScrollView(this).apply { addView(content) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("PLOT") { _, _ ->
                try {
                    val expression = fields[0].text.toString().trim()
                    require(expression.isNotEmpty()) { "Enter a function of x" }
                    val xMin = fields[1].text.toString().toDouble()
                    val xMax = fields[2].text.toString().toDouble()
                    val yMin = fields[3].text.toString().toDouble()
                    val yMax = fields[4].text.toString().toDouble()
                    require(listOf(xMin, xMax, yMin, yMax).all { it.isFinite() } &&
                        xMin < xMax && yMin < yMax) { "Enter finite bounds with each minimum below its maximum" }
                    val graph = GraphPlotView(this, expression, xMin, xMax, yMin, yMax, angleMode)
                    val readout = TextView(this).apply {
                        setTextColor(gold); textSize = 13f; gravity = Gravity.CENTER
                    }
                    graph.traceLabel = { readout.text = it }
                    val seek = SeekBar(this).apply {
                        max = 1000
                        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                                graph.setTrace(xMin + (xMax - xMin) * progress / 1000.0)
                            }
                            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
                            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
                        })
                    }
                    val graphContent = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(12), dp(8), dp(12), dp(8))
                        addView(graph, LinearLayout.LayoutParams(-1, dp(270)))
                        addView(readout, LinearLayout.LayoutParams(-1, dp(38)))
                        addView(seek, LinearLayout.LayoutParams(-1, dp(42)))
                    }
                    graph.setTrace((xMin + xMax) / 2.0)
                    AlertDialog.Builder(this).setTitle("MATRIX GRAPH • ${angleMode.name}")
                        .setView(graphContent).setPositiveButton("Close", null).show()
                } catch (error: Exception) {
                    AlertDialog.Builder(this).setTitle("Cannot plot")
                        .setMessage(error.message ?: "Check the function and bounds")
                        .setPositiveButton("OK", null).show()
                }
            }.show()
    }

    private fun showTableForm() {
        showToolForm("FUNCTION TABLE", listOf("f(x)", "Start x", "End x", "Step")) { v ->
            val rows = DataTableEngine.generate(v[0], v[1].toDouble(), v[2].toDouble(), v[3].toDouble())
            showTableResult(v[0], rows)
            "Generated ${rows.size} rows"
        }
    }

    private fun showTableResult(expression: String, rows: List<DataTableEngine.Row>) {
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(8), dp(14), dp(8)) }
        content.addView(TextView(this).apply {
            text = "f(x) = $expression\n\n" + rows.joinToString("\n") { "${formatResult(it.x).padEnd(14)} ${formatResult(it.y)}" }
            setTextColor(Color.WHITE); typeface = Typeface.MONOSPACE; textSize = 13f
        })
        AlertDialog.Builder(this).setTitle("TABLE • ${rows.size} ROWS").setView(ScrollView(this).apply { addView(content) })
            .setNegativeButton("Close", null)
            .setPositiveButton("EXPORT CSV") { _, _ -> requestCsvExport(DataTableEngine.toCsv(rows), "MATRIX-table.csv") }
            .show()
    }

    private fun showDataSheet() {
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(6), dp(12), dp(6)) }
        val scroll = ScrollView(this)
        val cells = mutableListOf<Pair<EditText, EditText>>()
        content.addView(TextView(this).apply {
            text = "Enter paired X and Y values. Empty rows are ignored."
            setTextColor(gold); textSize = 12f
        })
        repeat(10) { index ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val x = EditText(this).apply { hint = "X${index + 1}"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED; setTextColor(Color.WHITE); setSingleLine(true) }
            val y = EditText(this).apply { hint = "Y${index + 1}"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED; setTextColor(Color.WHITE); setSingleLine(true) }
            row.addView(x, LinearLayout.LayoutParams(0, dp(48), 1f))
            row.addView(y, LinearLayout.LayoutParams(0, dp(48), 1f))
            content.addView(row)
            cells += x to y
        }
        scroll.addView(content)
        AlertDialog.Builder(this).setTitle("MATRIX DATA SHEET").setView(scroll).setNegativeButton("Close", null)
            .setNeutralButton("SUMMARY") { _, _ ->
                runCatching {
                    val pairs = cells.mapNotNull { (x, y) ->
                        val xText = x.text.toString().trim()
                        val yText = y.text.toString().trim()
                        if (xText.isEmpty() && yText.isEmpty()) null
                        else {
                            require(xText.isNotEmpty() && yText.isNotEmpty()) {
                                "Each data row needs both an X and a Y value"
                            }
                            xText.toDouble() to yText.toDouble()
                        }
                    }
                    require(pairs.size >= 2) { "Enter at least two complete paired rows" }
                    require(pairs.all { it.first.isFinite() && it.second.isFinite() }) { "Data values must be finite" }
                    val regression = StatisticsEngine.regression(pairs.map { it.first }, pairs.map { it.second })
                    AlertDialog.Builder(this).setTitle("DATA SUMMARY")
                        .setMessage("Rows = ${pairs.size}\nX mean = ${formatResult(pairs.map { it.first }.average())}\nY mean = ${formatResult(pairs.map { it.second }.average())}\nRegression slope = ${formatResult(regression.slope)}\nR² = ${formatResult(regression.rSquared)}")
                        .setPositiveButton("OK", null).show()
                }.onFailure { Toast.makeText(this, it.message ?: "Invalid data", Toast.LENGTH_LONG).show() }
            }
            .setPositiveButton("EXPORT CSV") { _, _ ->
                runCatching {
                    val pairs = cells.mapNotNull { (x, y) ->
                        val xText = x.text.toString().trim()
                        val yText = y.text.toString().trim()
                        if (xText.isEmpty() && yText.isEmpty()) null
                        else {
                            require(xText.isNotEmpty() && yText.isNotEmpty()) {
                                "Each exported row needs both an X and a Y value"
                            }
                            val xv = xText.toDouble()
                            val yv = yText.toDouble()
                            require(xv.isFinite() && yv.isFinite()) { "Data values must be finite" }
                            xv to yv
                        }
                    }
                    require(pairs.isNotEmpty()) { "Enter at least one complete X/Y row before exporting" }
                    val csv = buildString {
                        append("x,y\r\n")
                        pairs.forEach { (x, y) ->
                            append(x).append(',').append(y).append("\r\n")
                        }
                    }
                    requestCsvExport(csv, "MATRIX-data.csv")
                }.onFailure {
                    Toast.makeText(this, it.message ?: "Invalid data", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun requestCsvExport(csv: String, filename: String) {
        pendingCsv = csv
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, filename)
        }
        startActivityForResult(intent, 7412)
    }

    @Deprecated("Deprecated in Android API Activity; retained for broad API compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 7412 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            val csv = pendingCsv
            if (uri != null && csv != null) {
                runCatching {
                    contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                        ?: error("Cannot open selected destination")
                    Toast.makeText(this, "CSV exported successfully", Toast.LENGTH_LONG).show()
                }.onFailure { Toast.makeText(this, it.message ?: "Export failed", Toast.LENGTH_LONG).show() }
            }
            pendingCsv = null
        }
    }

    private fun showToolForm(title: String, labels: List<String>, solve: (List<String>) -> String) {
        val fields = mutableListOf<EditText>()
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(6), dp(20), dp(4)) }
        labels.forEach { label ->
            val field = EditText(this).apply {
                hint = label; setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); textSize = 14f
            }
            fields += field
            content.addView(field, LinearLayout.LayoutParams(-1, dp(50)))
        }
        AlertDialog.Builder(this).setTitle(title).setView(ScrollView(this).apply { addView(content) })
            .setNegativeButton("Cancel", null)
            .setPositiveButton("RUN") { _, _ ->
                try {
                    val output = solve(fields.map { it.text.toString().trim() })
                    AlertDialog.Builder(this).setTitle("MATRIX • RESULT").setMessage(output).setPositiveButton("OK", null).show()
                } catch (error: Exception) {
                    AlertDialog.Builder(this).setTitle("Cannot calculate").setMessage(error.message ?: "Check the entered values").setPositiveButton("OK", null).show()
                }
            }.show()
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
        expressionPreview.text = ExpressionDisplay.styled(input).ifBlank { " " }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}