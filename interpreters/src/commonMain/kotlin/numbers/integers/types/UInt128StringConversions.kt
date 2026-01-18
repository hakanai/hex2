package garden.ephemeral.hex.interpreters.numbers.integers.types

private const val MIN_RADIX = 2
private const val MAX_RADIX = 36

// For each base `b`, the largest number of digits you can fit in Long.
// I.e., the largest `n` such that `b^n` fits in Long.
private val DIGITS_PER_LONG = intArrayOf(
    0, 0,
    62, 39, 31, 27, 24, 22, 20, 19, 18, 18, 17, 17, 16, 16, 15, 15, 15, 14,
    14, 14, 14, 13, 13, 13, 13, 13, 13, 12, 12, 12, 12, 12, 12, 12, 12
)

// For each base `b`, the largest `b^n` that still fits in Long.
// Long and not ULong, because we don't want to have to deal with the sign.
@OptIn(ExperimentalUnsignedTypes::class)
private val LARGEST_POWERS = ulongArrayOf(
    0U, 0U, 4611686018427387904u, 4052555153018976267u, 4611686018427387904u,
    7450580596923828125u, 4738381338321616896u, 3909821048582988049u,
    1152921504606846976u, 1350851717672992089u, 1000000000000000000u,
    5559917313492231481u, 2218611106740436992u, 8650415919381337933u,
    2177953337809371136u, 6568408355712890625u, 1152921504606846976u,
    2862423051509815793u, 6746640616477458432u, 799006685782884121u,
    1638400000000000000u, 3243919932521508681u, 6221821273427820544u,
    504036361936467383u, 876488338465357824u, 1490116119384765625u,
    2481152873203736576u, 4052555153018976267u, 6502111422497947648u,
    353814783205469041u, 531441000000000000u, 787662783788549761u,
    1152921504606846976u, 1667889514952984961u, 2386420683693101056u,
    3379220508056640625u, 4738381338321616896u,
)

private fun requireValidRadix(radix: Int) {
    require(radix in MIN_RADIX..MAX_RADIX) { "Radix must be in range 0..36" }
}

@OptIn(ExperimentalUnsignedTypes::class)
internal fun uint128ToString(value: UInt128, radix: Int = 10): String {
    requireValidRadix(radix)

    val largestPowerForLong = LARGEST_POWERS[radix]
    if (value < largestPowerForLong.toUInt128()) {
        return value.low.toLong().toString(radix)
    } else {
        val (quotient, remainder) = value.divRem(largestPowerForLong.toUInt128())
        val left = quotient.toString(radix)
        val right = remainder.toLong().toString(radix).padStart(length = DIGITS_PER_LONG[radix], padChar = '0')
        return left + right
    }
}

@OptIn(ExperimentalUnsignedTypes::class)
fun String.toUInt128OrNull(radix: Int = 10): UInt128? {
    requireValidRadix(radix)

    val maxDigitsForLong = DIGITS_PER_LONG[radix]
    if (this.length <= maxDigitsForLong) {
        return this.toULongOrNull(radix = radix)?.toUInt128()
    } else {

        val left = dropLast(maxDigitsForLong).toUInt128OrNull(radix = radix)
        val right = takeLast(maxDigitsForLong).toULongOrNull(radix = radix)
        if (left == null || right == null) {
            return null
        }

        return left * LARGEST_POWERS[radix] + right.toUInt128()


    }
}

fun String.toUInt128(radix: Int = 10): UInt128 = toUInt128OrNull(radix)
    ?: throw NumberFormatException("Invalid number format: '$this'")
