package com.matrix.calculator

/** Validation rules shared by the personal workflow UI and its tests. */
object PersonalWorkflow {
    const val MAX_NAMED_REGISTERS = 20
    const val MAX_REGISTER_NAME_LENGTH = 24

    fun normalizeRegisterName(raw: String): String {
        val name = raw.trim().replace(Regex("\\s+"), " ")
        require(name.isNotEmpty()) { "Register name cannot be empty" }
        require(name.length <= MAX_REGISTER_NAME_LENGTH) { "Register name must be 24 characters or fewer" }
        require(name.none { it.isISOControl() || it == '\\t' || it == '\\n' }) { "Register name contains unsupported characters" }
        return name
    }

    fun validateRegisterValue(value: Double): Double {
        require(value.isFinite()) { "Register value must be finite" }
        return value
    }
}
