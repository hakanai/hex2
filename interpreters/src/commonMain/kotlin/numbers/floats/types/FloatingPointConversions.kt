package garden.ephemeral.hex.interpreters.numbers.floats.types

/**
 * Conversion methods common across all floating point types.
 */
interface FloatingPointConversions {
    fun toFloat16(): Float16
    fun toFloat32(): Float32
    fun toFloat64(): Float64
    fun toFloat128(): Float128

    fun toFloat(): Float = toFloat32().toFloat()
    fun toDouble(): Double = toFloat64().toDouble()
}