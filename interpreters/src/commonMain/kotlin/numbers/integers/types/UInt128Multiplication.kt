package garden.ephemeral.hex.interpreters.numbers.integers.types

private fun wideningMultiply(a: ULong, b: ULong): Pair<ULong, ULong> {
    val a0 = a and 0xffffffffu
    val a1 = a shr 32
    val b0 = b and 0xffffffffu
    val b1 = b shr 32

    val p00 = a0 * b0
    val p01 = a0 * b1
    val p10 = a1 * b0
    val p11 = a1 * b1

    val mid = (p00 shr 32) + (p01 and 0xffffffffu) + (p10 and 0xffffffffu)

    val lo = (p00 and 0xffffffffu) or (mid shl 32)
    val hi = p11 + (p01 shr 32) + (p10 shr 32) + (mid shr 32)

    return hi to lo
}

internal fun twoLimbMultiply(left: UInt128, right: UInt128): UInt128 {
    val (high0, low0) = wideningMultiply(left.low, right.low)
    val (_, high1) = wideningMultiply(left.low, right.high)
    val (_, high2) = wideningMultiply(left.high, right.low)
    return UInt128(high0 + high1 + high2, low0)
}
