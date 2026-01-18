package garden.ephemeral.hex.interpreters.numbers.integers.types

private fun UInt128.getBitAt(bitIndex: Int): ULong = if (bitIndex >= 64) {
    (high shr (bitIndex - 64)) and 1UL
} else {
    (low shr bitIndex) and 1UL
}

private fun UInt128.setBitAt(bitIndex: Int): UInt128 = if (bitIndex >= 64) {
    UInt128(high or (1UL shl (bitIndex - 64)), low)
} else {
    UInt128(high, low or (1UL shl bitIndex))
}

@OptIn(ExperimentalUnsignedTypes::class)
internal fun longDivide(dividend: UInt128, divisor: UInt128): Pair<UInt128, UInt128> {
    assert(divisor.high != 0UL || divisor.low != 0UL)

    var quotient: UInt128 = UInt128.ZERO
    var remainder: UInt128 = UInt128.ZERO

    val startIndex = 127 - dividend.countLeadingZeroBits()

    for (bitIndex in startIndex.downTo(0)) {
        remainder = remainder shl 1
        remainder = remainder or dividend.getBitAt(bitIndex).toUInt128()

        if (remainder >= divisor) {
            remainder -= divisor
            quotient = quotient.setBitAt(bitIndex)
        }
    }

    return Pair(quotient, remainder)
}
