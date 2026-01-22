package garden.ephemeral.hex.interpreters.numbers.floats.types

private val DOUBLE_MIN_NORMAL = Double.fromBits(0b0_000_0000_0001_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000)

/**
 * Missing from Kotlin's [Double] API and with no equivalent.
 */
val Double.Companion.MIN_NORMAL get() = DOUBLE_MIN_NORMAL
