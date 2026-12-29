package com.matrix.calculator

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import java.util.Locale

/** Dedicated offline workbench for batches 4–6. */
class AdvancedToolsActivity : Activity() {
    private val gold = Color.rgb(215, 177, 92)
    private val bg = Color.rgb(12, 14, 18)
    private val panel = Color.rgb(27, 30, 36)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(bg)
        }
        val title = TextView(this).apply {
            text = "M A T R I X   /   ADVANCED"
            textSize = 19f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(gold)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        root.addView(title)
        val subtitle = TextView(this).apply {
            text = "OFFLINE MATHEMATICAL WORKBENCH"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, dp(18))
        }
        root.addView(subtitle)
        section(root, "04  •  ADVANCED NUMBER SYSTEMS")
        tool(root, "Complex numbers", "Arithmetic, conjugate, magnitude and integer powers") { showNumberHub() }
        tool(root, "Matrices & vectors", "Matrix algebra, determinants, inverses and vector products") { showMatrixVectorHub() }
        tool(root, "Base-N & bitwise", "Convert bases 2–36 and perform fixed-width bitwise operations") { showBaseHub() }
        section(root, "05  •  STATISTICS & PROBABILITY")
        tool(root, "Descriptive statistics", "Mean, median, mode, quartiles, variance and deviation") { showStatistics() }
        tool(root, "Regression & probability", "Linear fit, combinations, permutations and distributions") { showProbabilityHub() }
        section(root, "06  •  VISUAL MATHEMATICS")
        tool(root, "Function table", "Generate x/y values and share as CSV") { showTableForm() }
        tool(root, "Function plot", "Plot y = f(x) with a movable trace marker") { showPlotForm() }
        val back = TextView(this).apply {
            text = "←  BACK TO CALCULATOR"
            setTextColor(gold)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(18), dp(12), dp(14))
            setOnClickListener { finish() }
        }
        root.addView(back)
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }

    private fun section(root: LinearLayout, label: String) {
        root.addView(TextView(this).apply {
            text = label
            setTextColor(gold)
            textSize = 11f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(8))
        })
    }

    private fun tool(root: LinearLayout, name: String, description: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(panel); cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(75, 65, 48))
            }
            setOnClickListener { action() }
        }
        card.addView(TextView(this).apply {
            text = name; setTextColor(Color.WHITE); textSize = 15f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        })
        card.addView(TextView(this).apply {
            text = description; setTextColor(Color.LTGRAY); textSize = 11f
            setPadding(0, dp(4), 0, 0)
        })
        val lp = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(4), 0, dp(5)) }
        root.addView(card, lp)
    }

    private fun showNumberHub() {
        AlertDialog.Builder(this).setTitle("COMPLEX NUMBERS")
            .setItems(arrayOf("Add", "Subtract", "Multiply", "Divide", "Conjugate A", "Magnitude A", "A raised to integer power")) { _, which ->
                if (which == 6) form("Complex integer power", listOf("Real part", "Imaginary part", "Integer exponent")) { v ->
                    ComplexNumber(v[0].toDouble(), v[1].toDouble()).pow(v[2].toInt()).toString()
                } else if (which == 4) form("Complex conjugate", listOf("Real part", "Imaginary part")) { v ->
                    ComplexNumber(v[0].toDouble(), v[1].toDouble()).conjugate().toString()
                } else if (which == 5) form("Complex magnitude", listOf("Real part", "Imaginary part")) { v ->
                    ComplexNumber(v[0].toDouble(), v[1].toDouble()).magnitude().toString()
                } else form("Complex arithmetic", listOf("A real", "A imaginary", "B real", "B imaginary")) { v ->
                    val a = ComplexNumber(v[0].toDouble(), v[1].toDouble())
                    val b = ComplexNumber(v[2].toDouble(), v[3].toDouble())
                    when (which) {
                        0 -> a + b
                        1 -> a - b
                        2 -> a * b
                        else -> a / b
                    }.toString()
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun showMatrixVectorHub() {
        AlertDialog.Builder(this).setTitle("MATRICES & VECTORS")
            .setItems(arrayOf("Matrix add", "Matrix subtract", "Matrix multiply", "Transpose", "Determinant", "Inverse", "Vector dot product", "Vector cross product (3D)", "Vector magnitude", "Angle between vectors")) { _, which ->
                if (which <= 2) form("Matrix operation", listOf("Matrix A  (rows separated by ;, values by commas)", "Matrix B")) { v ->
                    val a = NumericMatrix.parse(v[0])
                    val b = if (which <= 2) NumericMatrix.parse(v[1]) else a
                    when (which) { 0 -> a + b; 1 -> a - b; else -> a * b }.rows.joinToString("\n") { it.joinToString("   ") }
                }
                else if (which in 3..5) form("Matrix operation", listOf("Matrix A  (example: 1,2;3,4)")) { v ->
                    val a = NumericMatrix.parse(v[0])
                    when (which) {
                        3 -> a.transpose().rows.joinToString("\n") { it.joinToString("   ") }
                        4 -> a.determinant().toString()
                        else -> a.inverse().rows.joinToString("\n") { it.joinToString("   ") }
                    }
                }
                else form("Vector operation", listOf("Vector A (comma-separated)", "Vector B (comma-separated)")) { v ->
                    val a = VectorEngine.parse(v[0]); val b = VectorEngine.parse(v[1])
                    when (which) {
                        6 -> VectorEngine.dot(a, b).toString()
                        7 -> VectorEngine.cross(a, b).joinToString(", ")
                        8 -> "Magnitude A = ${VectorEngine.magnitude(a)}\nMagnitude B = ${VectorEngine.magnitude(b)}"
                        else -> "${VectorEngine.angleDegrees(a, b)}°"
                    }
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun showBaseHub() {
        AlertDialog.Builder(this).setTitle("BASE-N & BITWISE")
            .setItems(arrayOf("Convert integer base", "Bitwise operation")) { _, which ->
                if (which == 0) form("Base conversion", listOf("Value", "Source base (2–36)", "Target base (2–36)")) { v ->
                    NumberBaseEngine.convert(v[0], v[1].toInt(), v[2].toInt())
                } else form("Bitwise operation", listOf("A (integer)", "B / shift amount", "Input base (2–36)", "Operation: AND, OR, XOR, NOT, SHL, SHR", "NOT bit width (default 32)")) { v ->
                    val width = v[4].ifBlank { "32" }.toInt()
                    NumberBaseEngine.bitwise(v[0], v[1], v[2].toInt(), v[3], width).toString(v[2].toInt()).uppercase(Locale.US)
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun showStatistics() {
        form("DESCRIPTIVE STATISTICS", listOf("Data values (comma, semicolon or space separated)")) { v ->
            val s = StatisticsEngine.summarize(StatisticsEngine.parseList(v[0]))
            "n = ${s.count}\nΣx = ${s.sum}\nMean = ${s.mean}\nMedian = ${s.median}\nMode = ${s.modes.ifEmpty { listOf("No mode") }.joinToString()}\nMin = ${s.minimum}\nMax = ${s.maximum}\nRange = ${s.maximum - s.minimum}\nPopulation variance = ${s.populationVariance}\nSample variance = ${s.sampleVariance}\nPopulation SD = ${s.populationStdDev}\nSample SD = ${s.sampleStdDev}"
        }
    }

    private fun showProbabilityHub() {
        AlertDialog.Builder(this).setTitle("STATISTICS & PROBABILITY")
            .setItems(arrayOf("Linear regression", "Combinations nCr", "Permutations nPr", "Binomial probability P(X = k)", "Normal cumulative probability")) { _, which ->
                when (which) {
                    0 -> form("Linear regression", listOf("X values", "Y values (paired in same order)")) { v ->
                        val r = StatisticsEngine.regression(StatisticsEngine.parseList(v[0]), StatisticsEngine.parseList(v[1]))
                        "y = ${r.slope}x + ${r.intercept}\nr = ${r.correlation}\nR² = ${r.rSquared}"
                    }
                    1 -> form("Combinations", listOf("n", "r")) { v -> StatisticsEngine.combinations(v[0].toInt(), v[1].toInt()).toString() }
                    2 -> form("Permutations", listOf("n", "r")) { v -> StatisticsEngine.permutations(v[0].toInt(), v[1].toInt()).toString() }
                    3 -> form("Binomial probability", listOf("Trials n", "Successes k", "Success probability p (0–1)")) { v ->
                        StatisticsEngine.binomialProbability(v[0].toInt(), v[1].toInt(), v[2].toDouble()).toString()
                    }
                    else -> form("Normal CDF", listOf("x", "Mean μ (default 0)", "Standard deviation σ (default 1)")) { v ->
                        StatisticsEngine.normalCdf(v[0].toDouble(), v[1].ifBlank { "0" }.toDouble(), v[2].ifBlank { "1" }.toDouble()).toString()
                    }
                }
            }.setNegativeButton("Close", null).show()
    }

    private fun showTableForm() {
        form("FUNCTION TABLE  •  y = f(x)", listOf("Expression in x (e.g. x^2+sin(x))", "Start x", "End x", "Step")) { v ->
            val rows = DataTableEngine.generate(v[0], v[1].toDouble(), v[2].toDouble(), v[3].toDouble())
            showTable(rows)
            "Generated ${rows.size} rows."
        }
    }

    private fun showTable(rows: List<DataTableEngine.Row>) {
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(8)) }
        val header = TextView(this).apply { text = "       x                         y"; setTextColor(gold); typeface = Typeface.MONOSPACE }
        content.addView(header)
        rows.forEach { row ->
            content.addView(TextView(this).apply {
                text = String.format(Locale.US, "%12.5f       %12.5f", row.x, row.y)
                setTextColor(Color.WHITE); typeface = Typeface.MONOSPACE; textSize = 12f
            })
        }
        val scroll = ScrollView(this).apply { addView(content) }
        AlertDialog.Builder(this).setTitle("MATRIX DATA TABLE").setView(scroll)
            .setNeutralButton("SHARE CSV") { _, _ ->
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_SUBJECT, "MATRIX function table")
                    putExtra(Intent.EXTRA_TEXT, DataTableEngine.toCsv(rows))
                }
                startActivity(Intent.createChooser(send, "Export table"))
            }.setPositiveButton("Done", null).show()
    }

    private fun showPlotForm() {
        form("FUNCTION PLOT", listOf("Expression in x", "x minimum", "x maximum", "y minimum", "y maximum")) { v ->
            showPlot(v[0], v[1].toDouble(), v[2].toDouble(), v[3].toDouble(), v[4].toDouble())
            "Plot generated."
        }
    }

    private fun showPlot(expression: String, xMin: Double, xMax: Double, yMin: Double, yMax: Double) {
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), dp(8), dp(8), dp(8)) }
        val label = TextView(this).apply { text = "Move the slider to trace the curve"; setTextColor(gold); textSize = 12f }
        val graph = GraphPlotView(this, expression, xMin, xMax, yMin, yMax)
        graph.traceLabel = { label.text = it }
        val slider = SeekBar(this).apply {
            max = 1000
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    graph.setTrace(xMin + (xMax - xMin) * progress / 1000.0)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        content.addView(label)
        content.addView(graph, LinearLayout.LayoutParams(-1, dp(340)))
        content.addView(slider)
        AlertDialog.Builder(this).setTitle("y = $expression").setView(content)
            .setPositiveButton("Close", null).show()
    }

    private fun form(title: String, hints: List<String>, solve: (List<String>) -> String) {
        val fields = mutableListOf<EditText>()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        hints.forEach { hint ->
            val field = EditText(this).apply {
                this.hint = hint
                setSingleLine(true)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                textSize = 14f
            }
            fields += field
            content.addView(field, LinearLayout.LayoutParams(-1, dp(52)))
        }
        val scroll = ScrollView(this).apply { addView(content) }
        AlertDialog.Builder(this).setTitle(title).setView(scroll)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("CALCULATE") { _, _ ->
                try {
                    val output = solve(fields.map { it.text.toString().trim() })
                    AlertDialog.Builder(this).setTitle("MATRIX RESULT").setMessage(output)
                        .setPositiveButton("OK", null).show()
                } catch (error: Exception) {
                    AlertDialog.Builder(this).setTitle("Cannot calculate")
                        .setMessage(error.message ?: "Check the entered values")
                        .setPositiveButton("OK", null).show()
                }
            }.show()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
