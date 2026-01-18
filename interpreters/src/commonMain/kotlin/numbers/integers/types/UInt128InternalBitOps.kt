package garden.ephemeral.hex.interpreters.numbers.integers.types

internal fun UInt128.countLeadingZeroBits(): Int {
    val highCount = high.countLeadingZeroBits()
    return if (highCount < 64) {
        highCount
    } else {
        64 + low.countLeadingZeroBits()
    }
}
