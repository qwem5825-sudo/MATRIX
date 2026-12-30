package com.matrix.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.pow

/** Offline everyday engineering and finance helpers. All public inputs are validated. */
object ProfessionalTools {
    data class InterestResult(val interest: Double, val total: Double)

    fun simpleInterest(principal: Double, annualRatePercent: Double, years: Double): InterestResult {
        require(principal.isFinite() && principal >= 0.0) { "Principal must be finite and non-negative" }
        require(annualRatePercent.isFinite() && annualRatePercent >= 0.0) { "Rate must be finite and non-negative" }
        require(years.isFinite() && years >= 0.0) { "Years must be finite and non-negative" }
        val interest = principal * annualRatePercent / 100.0 * years
        val total = principal + interest
        require(interest.isFinite() && total.isFinite()) { "Financial result is out of range" }
        return InterestResult(interest, total)
    }

    fun compoundAmount(principal: Double, annualRatePercent: Double, compoundsPerYear: Int, years: Double): Double {
        require(principal.isFinite() && principal >= 0.0) { "Principal must be finite and non-negative" }
        require(annualRatePercent.isFinite() && annualRatePercent >= 0.0) { "Rate must be finite and non-negative" }
        require(compoundsPerYear in 1..365) { "Compounds per year must be between 1 and 365" }
        require(years.isFinite() && years >= 0.0 && years <= 1000.0) { "Years must be between 0 and 1000" }
        val result = principal * (1.0 + annualRatePercent / 100.0 / compoundsPerYear).pow(compoundsPerYear * years)
        require(result.isFinite()) { "Compound amount is out of range" }
        return result
    }

    fun monthlyLoanPayment(principal: Double, annualRatePercent: Double, months: Int): Double {
        require(principal.isFinite() && principal > 0.0) { "Loan principal must be positive and finite" }
        require(annualRatePercent.isFinite() && annualRatePercent >= 0.0) { "Rate must be finite and non-negative" }
        require(months in 1..1200) { "Payment count must be between 1 and 1200 months" }
        val monthlyRate = annualRatePercent / 1200.0
        val payment = if (monthlyRate == 0.0) principal / months
            else principal * monthlyRate / (1.0 - (1.0 + monthlyRate).pow(-months))
        require(payment.isFinite()) { "Monthly payment is out of range" }
        return payment
    }

    private fun parseDate(value: String): Long {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val position = ParsePosition(0)
        val parsed = formatter.parse(value, position)
        require(parsed != null && position.index == value.length) { "Use a valid date in YYYY-MM-DD format" }
        return parsed.time
    }

    fun daysBetween(start: String, end: String): Long {
        val dayMillis = 86_400_000L
        return (parseDate(end) - parseDate(start)) / dayMillis
    }

    fun addDays(date: String, days: Long): String {
        require(days in -3_650_000L..3_650_000L) { "Day offset is outside the supported range" }
        val millis = Math.addExact(parseDate(date), Math.multiplyExact(days, 86_400_000L))
        return SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(java.util.Date(millis))
    }

    fun unitCategories(): List<String> = listOf("Length", "Mass", "Temperature", "Speed", "Area", "Volume", "Energy", "Pressure")

    private val unitFactors = mapOf(
        "Length" to mapOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001, "mi" to 1609.344, "ft" to 0.3048, "in" to 0.0254),
        "Mass" to mapOf("kg" to 1.0, "g" to 0.001, "mg" to 0.000001, "lb" to 0.45359237, "oz" to 0.028349523125),
        "Speed" to mapOf("m/s" to 1.0, "km/h" to (1.0 / 3.6), "mph" to 0.44704, "ft/s" to 0.3048),
        "Area" to mapOf("m²" to 1.0, "km²" to 1_000_000.0, "cm²" to 0.0001, "ft²" to 0.09290304, "acre" to 4046.8564224),
        "Volume" to mapOf("L" to 1.0, "mL" to 0.001, "m³" to 1000.0, "gal (US)" to 3.785411784, "ft³" to 28.316846592),
        "Energy" to mapOf("J" to 1.0, "kJ" to 1000.0, "cal" to 4.184, "kcal" to 4184.0, "Wh" to 3600.0, "kWh" to 3_600_000.0),
        "Pressure" to mapOf("Pa" to 1.0, "kPa" to 1000.0, "bar" to 100_000.0, "atm" to 101_325.0, "psi" to 6894.757293168)
    )

    fun units(category: String): List<String> {
        require(category in unitCategories()) { "Unknown unit category" }
        return if (category == "Temperature") listOf("°C", "°F", "K")
            else unitFactors[category]?.keys?.toList() ?: emptyList()
    }

    fun convertUnit(value: Double, category: String, from: String, to: String): Double {
        require(value.isFinite()) { "Value must be finite" }
        require(from in units(category) && to in units(category)) { "Unsupported unit for $category" }
        val result = if (category == "Temperature") {
            val celsius = when (from) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                else -> value - 273.15
            }
            when (to) {
                "°C" -> celsius
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                else -> celsius + 273.15
            }
        } else {
            val factors = unitFactors.getValue(category)
            value * factors.getValue(from) / factors.getValue(to)
        }
        require(result.isFinite()) { "Converted value is out of range" }
        return result
    }

    fun constants(): List<Triple<String, String, String>> = listOf(
        Triple("Speed of light (c)", "299792458 m/s", "Exact SI-defined value"),
        Triple("Gravitational constant (G)", "6.67430 × 10⁻¹¹ m³·kg⁻¹·s⁻²", "CODATA 2018 recommended value"),
        Triple("Planck constant (h)", "6.62607015 × 10⁻³⁴ J·s", "Exact SI-defined value"),
        Triple("Elementary charge (e)", "1.602176634 × 10⁻¹⁹ C", "Exact SI-defined value"),
        Triple("Avogadro constant (Nₐ)", "6.02214076 × 10²³ mol⁻¹", "Exact SI-defined value"),
        Triple("Boltzmann constant (k)", "1.380649 × 10⁻²³ J·K⁻¹", "Exact SI-defined value"),
        Triple("Standard gravity (g₀)", "9.80665 m/s²", "Conventional standard value"),
        Triple("Gas constant (R)", "8.314462618 J·mol⁻¹·K⁻¹", "CODATA value")
    )

    fun roundSignificant(valueText: String, significantFigures: Int): String {
        require(significantFigures in 1..15) { "Significant figures must be between 1 and 15" }
        val value = valueText.trim().toBigDecimalOrNull() ?: throw IllegalArgumentException("Enter a valid number")
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
        val rounded = value.round(MathContext(significantFigures, RoundingMode.HALF_UP)).stripTrailingZeros()
        return rounded.toEngineeringString()
    }
}
