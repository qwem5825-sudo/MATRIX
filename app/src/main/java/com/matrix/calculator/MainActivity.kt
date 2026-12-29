package com.matrix.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DecimalFormat

class MainActivity : Activity() {
    private val gold = Color.rgb(215, 177, 92)
    private val background = Color.rgb(12, 14, 18)
    private val panel = Color.rgb(25, 28, 34)
    private lateinit var expression: TextView
    private lateinit var result: TextView
    private var input = ""
    private var answer = 0.0
    private var justEvaluated = false
    private var shiftEnabled = false
    private var angleMode = CalculatorEngine.AngleMode.DEG
    private val formatter = DecimalFormat("0.##########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(14))
            setBackgroundColor(background)
        }
        val brand = TextView(this).apply {
            text = "M A T R I X"
            setTextColor(gold); textSize = 17f; letterSpacing = .22f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, dp(38)))

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(18), dp(16), dp(18), dp(18))
            setBackgroundColor(Color.rgb(205, 211, 190))
            elevation = dp(5).toFloat()
        }
        expression = TextView(this).apply {
            text = "DEG   MATRIX SCIENTIFIC"
            textSize = 14f; setTextColor(Color.rgb(65, 75, 58))
            gravity = Gravity.END; typeface = Typeface.MONOSPACE
        }
        result = TextView(this).apply {
            text = "0"; textSize = 38f
            setTextColor(Color.rgb(25, 35, 27))
            gravity = Gravity.END
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            maxLines = 2
        }
        screen.addView(expression, LinearLayout.LayoutParams(-1, dp(34)))
        screen.addView(result, LinearLayout.LayoutParams(-1, dp(74)))
        root.addView(screen, LinearLayout.LayoutParams(-1, 0, 1.1f))

        val mode = TextView(this).apply {
            text = "SCIENTIFIC     •     DEG     •     OFFLINE"
            setTextColor(gold); textSize = 11f; gravity = Gravity.CENTER
            letterSpacing = .08f
        }
        root.addView(mode, LinearLayout.LayoutParams(-1, dp(36)))

        val keys = listOf(
            listOf("SHIFT", "(", ")", "DEL", "AC"),
            listOf("sin", "cos", "tan", "√", "^"),
            listOf("ln", "log", "π", "e", "÷"),
            listOf("7", "8", "9", "×", "−"),
            listOf("4", "5", "6", "+", "Ans"),
            listOf("1", "2", "3", "0", "."),
            listOf("DEG", "±", "%", "=", "EXE")
        )
        keys.forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { key ->
                val button = Button(this).apply {
                    text = key; isAllCaps = false
                    textSize = if (key.length > 3) 11f else 15f
                    typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                    setTextColor(if (key in listOf("=", "EXE", "AC", "SHIFT")) Color.BLACK else gold)
                    background = rounded(if (key in listOf("=", "EXE")) gold else if (key in listOf("AC", "DEL", "SHIFT")) Color.rgb(83, 66, 39) else panel)
                    elevation = dp(4).toFloat()
                    setOnClickListener {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onKey(key)
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(3), dp(4), dp(3), dp(4))
                }
                line.addView(button, lp)
            }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(56)))
        }
        setContentView(root)
    }

    private fun rounded(color: Int): android.graphics.drawable.Drawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color); cornerRadius = dp(11).toFloat()
            setStroke(dp(1), if (color == gold) Color.rgb(242, 214, 145) else Color.rgb(54, 57, 62))
        }

    private fun onKey(key: String) {
        when (key) {
            "AC" -> { input = ""; justEvaluated = false; show("0") }
            "DEL" -> { input = input.dropLast(1); show(input.ifEmpty { "0" }) }
            "DEG" -> angleMode = if (angleMode == CalculatorEngine.AngleMode.DEG) CalculatorEngine.AngleMode.RAD else CalculatorEngine.AngleMode.DEG
            "=", "EXE" -> calculate()
            "Ans" -> append(formatter.format(answer))
            "±" -> append("(-")
            "%" -> append("/100")
            "sin", "cos", "tan", "ln", "log" -> append(if (shiftEnabled) "a$key(" else "$key(")
            "√" -> append("sqrt(")
            "π" -> append("pi")
            "e" -> append("e")
            "×" -> append("*")
            "÷" -> append("/")
            "−" -> append("-")
            "SHIFT" -> shiftEnabled = !shiftEnabled
            else -> append(key)
        }
        expression.text = (if (shiftEnabled) "SHIFT  " else "") + angleMode.name + "   " + input.ifEmpty { "Ready" }
    }

    private fun append(value: String) {
        if (justEvaluated && value.firstOrNull()?.isDigit() == true) input = ""
        input += value
        justEvaluated = false
        show(input)
    }

    private fun calculate() {
        try {
            val answerValue = CalculatorEngine.evaluate(input, angleMode)
            answer = answerValue
            val formatted = formatter.format(answerValue)
            result.text = formatted
            input = formatted
            justEvaluated = true
            shiftEnabled = false
        } catch (error: Exception) {
            result.text = "Math Error"
            expression.text = error.message ?: "Check expression"
        }
    }

    private fun show(value: String) { result.text = value }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
