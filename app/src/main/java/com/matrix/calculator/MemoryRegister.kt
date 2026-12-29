package com.matrix.calculator

/** Small finite-value memory register used by the calculator's MC/MR/M+/M- controls. */
class MemoryRegister(initialValue: Double = 0.0) {
    var value: Double = initialValue
        private set

    init {
        require(initialValue.isFinite()) { "Memory value must be finite" }
    }

    fun set(newValue: Double) {
        require(newValue.isFinite()) { "Memory value must be finite" }
        value = newValue
    }

    fun add(number: Double) {
        require(number.isFinite()) { "Memory input must be finite" }
        set(value + number)
    }

    fun subtract(number: Double) {
        require(number.isFinite()) { "Memory input must be finite" }
        set(value - number)
    }

    fun clear() {
        value = 0.0
    }
}
