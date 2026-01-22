package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Effectively ORs together the bits in the provided value.
 *
 * @param type the type of the value.
 * @param value the value.
 * @return either a zero or a one of the same type as the value.
 */
private fun <B : UnsignedInt<B>> orBits(type: BinaryFloatingPointCompanion<*, B>, value: B): B =
    if (value != type.bitsType.ZERO) type.bitsType.ONE else type.bitsType.ZERO

/**
 * Shifts bits to the right, "jamming" (OR-ing) together any non-zero bits
 * into the least significant bit.
 *
 * @param type the type of the value.
 * @param value the input value.
 * @param dist the distance to shift it to the right.
 * @return the shifted and jammed result.
 */
private fun <B : UnsignedInt<B>> shiftRightJam(type: BinaryFloatingPointCompanion<*, B>, value: B, dist: Int): B =
    if (dist < type.bitsType.SIZE_BITS - 1)
        (value shr dist) or orBits(type, value shl (type.bitsType.SIZE_BITS - dist))
    else
        orBits(type, value)

/**
 * Makes a NaN result with its sign consistent with the original value,
 * And the top bits of the mantissa kept from the original value, but
 * setting the quiet flag at the highest mantissa bit.
 *
 * @param sourceType the source floating point type.
 * @param targetType the target floating point type.
 * @param sign the sign of the original value.
 * @param mantissa the mantissa of the original value.
 * @return a value for NaN in the target type.
 */
private fun <TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> makeQNaNResult(
    sourceType: BinaryFloatingPointCompanion<*, *>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    sign: Int,
    mantissa: UnsignedInt<*>,
): TF {
    val shift = sourceType.mantissa.bits - targetType.mantissa.bits
    val newMantissa = (targetType.bitsType.ONE shl (targetType.mantissa.bits - 1)) or
            targetType.bitsType.fromValue(if (shift > 0) (mantissa shr shift) else (mantissa shl -shift))
    return targetType.newValue(
        sign = sign,
        exponent = targetType.exponent.overMax,
        mantissa = newMantissa,
    )
}

/**
 * Makes an infinity result with its sign consistent with the original value.
 *
 * @param targetType the target floating point type.
 * @param sign the sign of the original value.
 * @return a value for infinity in the target type.
 */
private fun <TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> makeInfinityResult(
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    sign: Int,
): TF = targetType.newValue(
    sign = sign,
    exponent = targetType.exponent.overMax,
    mantissa = targetType.mantissa.min,
)

/**
 * Makes either a QNaN or an infinity, depending on the contents of the mantissa.
 *
 * @param sourceType the source floating point type.
 * @param targetType the target floating point type.
 * @param sign the sign of the original value.
 * @param mantissa the mantissa of the original value.
 * @see [makeQNaNResult], [makeInfinityResult]
 * @return the result.
 */
private fun <TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> makeQNaNOrInfinityResult(
    sourceType: BinaryFloatingPointCompanion<*, *>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    sign: Int,
    mantissa: UnsignedInt<*>,
): TF = if (mantissa != sourceType.mantissa.min) {
    makeQNaNResult(sourceType = sourceType, targetType = targetType, sign = sign, mantissa = mantissa)
} else {
    makeInfinityResult(targetType = targetType, sign = sign)
}

/**
 * Makes a zero result with its sign consistent with the original value.
 *
 * @param sign the sign of the original value.
 * @param targetType the target floating point type.
 * @return a value for zero in the target type.
 */
private fun <TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> makeZeroResult(
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    sign: Int,
): TF = targetType.newValue(
    sign = sign,
    exponent = targetType.exponent.underMin,
    mantissa = targetType.mantissa.min,
)

/**
 * Rounds the floating point value given its individual components, then packs
 * the result into a floating point value.
 *
 * The assumption is that it's a normal value and the caller has included the
 * implicit leading bit in the mantissa.
 *
 * @param sourceType the type of the floating point value.
 * @param targetType the target type we are converting to.
 * @param sign the sign of the value.
 * @param exponent the exponent of the value.
 * @param mantissa the mantissa value, including the implicit leading bit.
 */
private fun <SF : AbstractBinaryFloat<SF, SB>, SB : UnsignedInt<SB>, TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> roundPackToTarget(
    sourceType: BinaryFloatingPointCompanion<SF, SB>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    sign: Int,
    exponent: Int,
    mantissa: SB,
): TF {
    var exponent: Int = exponent
    var mantissa = mantissa

    val zero = sourceType.bitsType.ZERO
    val one = sourceType.bitsType.ONE

    val roundBitCount = targetType.exponent.bits - 1
    val lsbMask = one shl roundBitCount
    val roundBitsMask = lsbMask - one
    val roundIncrement = roundBitsMask.takeHighestOneBit()
    var roundBits = mantissa and roundBitsMask

    val overflowDetectionBit = one shl (targetType.mantissa.bits + roundBitCount + 1)

    if (exponent < targetType.exponent.underMin) {
        // Exponent is far too low to be a subnormal, so shift it to the right and adjust the exponent
        // to match. This may result in all the bits being shifted off, giving a zero, and that is fine.
        mantissa = shiftRightJam(sourceType, mantissa, targetType.exponent.min - exponent)
        exponent = targetType.exponent.underMin
        roundBits = mantissa and roundBitsMask
    } else if ((exponent > targetType.exponent.max) ||
        (exponent >= targetType.exponent.max) && (mantissa + roundIncrement >= overflowDetectionBit)
    ) {
        // Either overflowed already or will overflow when the rounding is added.
        return makeInfinityResult(targetType = targetType, sign = sign)
    }

    // Round half even logic
    if ((roundBits > roundIncrement) ||
        (roundBits == roundIncrement && (mantissa and lsbMask) != zero)
    ) {
        mantissa += roundIncrement
    }

    // throw away the rounding bits
    mantissa = mantissa shr roundBitCount

    if (mantissa == zero) {
        // underflow to zero?
        exponent = targetType.exponent.underMin
    }

    // SoftFloat doesn't do this at the end of their equivalent function, but without it,
    // the tests don't pass. I have been unable to figure out why they don't need to do it.
    if (exponent in targetType.exponent.min..targetType.exponent.max) {
        mantissa -= (one shl targetType.mantissa.bits)
    }

    return targetType.newValue(
        sign = sign,
        exponent = exponent,
        mantissa = targetType.bitsType.fromValue(mantissa)
    )
}

/**
 * Normalizes the given subnormal mantissa into exponent and mantissa components.
 *
 * @param type the floating point type the mantissa belongs to.
 * @param mantissa the subnormal mantissa value.
 * @return the pair of exponent and mantissa, for the target type.
 */
private fun <TB : UnsignedInt<TB>> normalizeSubnormalMantissa(
    type: BinaryFloatingPointCompanion<*, TB>,
    mantissa: TB,
): Pair<Int, TB> {
    val shift = mantissa.countLeadingZeroBits() - type.exponent.bits
    // Ugly situation. The original logic I was following was working in biased exponents
    // but produced a very negative, very out-of-range result for an exponent from this method.
    // But removeBias takes the unsigned value, so you cannot pass it `1 - shift`!
    // Therefore, we remove the bias from an always-valid input like 1, and then subtract the shift.
    val newExponent = type.exponent.removeBias(type.bitsType.ONE) - shift
    val newMantissa = if (shift > 0) (mantissa shl shift) else (mantissa shr shift)
    return Pair(newExponent, newMantissa)
}

/**
 * Converts a value from a larger source type to a smaller target type.
 *
 * In such cases, we may lose information, so the resulting value may be an
 * approximation.
 *
 * @param sourceType the source type.
 * @param targetType the target type.
 * @param value the original value.
 * @return a value of the target type which represents the original value as
 *   close as possible.
 */
private fun <SF : AbstractBinaryFloat<SF, SB>, SB : UnsignedInt<SB>, TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> convertNarrowing(
    sourceType: BinaryFloatingPointCompanion<SF, SB>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    value: AbstractBinaryFloat<SF, SB>,
): TF {
    // Work in the source type for the mantissa, as only it can fit some values.
    val sign: Int = value.sign
    val exponent: Int = value.exponent
    var mantissa = value.mantissa

    if (exponent == sourceType.exponent.overMax) {
        return makeQNaNOrInfinityResult(
            sourceType = sourceType,
            targetType = targetType,
            sign = sign,
            mantissa = mantissa,
        )
    }

    val roundBitCount = targetType.exponent.bits - 1
    val mantissaBitCountWithRoundBits = targetType.mantissa.bits + roundBitCount
    val shift = sourceType.mantissa.bits - mantissaBitCountWithRoundBits

    mantissa = shiftRightJam(sourceType, mantissa, shift)

    if (exponent == sourceType.exponent.underMin && mantissa == sourceType.mantissa.min) {
        return makeZeroResult(sign = sign, targetType = targetType)
    }

    // Materialize the implicit bit
    mantissa = mantissa or (sourceType.bitsType.ONE shl mantissaBitCountWithRoundBits)

    // Intuitively, you would expect this exponent should be offset to account for
    // the rounding bits. After all, the original SoftFloat code does this.
    // But no, doing so produces incorrect results.
    return roundPackToTarget(
        sourceType = sourceType,
        targetType = targetType,
        sign = sign,
        exponent = exponent,
        mantissa = mantissa,
    )
}

/**
 * Converts a value from a smaller source type to a larger target type.
 *
 * In such cases, we should never lose information, but the type of the resulting
 * value may change from subnormal to normal.
 *
 * @param sourceType the source type.
 * @param targetType the target type.
 * @param value the original value.
 * @return a value of the target type which represents the original value as
 *   close as possible.
 */
private fun <SF : AbstractBinaryFloat<SF, SB>, SB : UnsignedInt<SB>, TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> convertWidening(
    sourceType: BinaryFloatingPointCompanion<SF, SB>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    value: AbstractBinaryFloat<SF, SB>,
): TF {
    val sign: Int = value.sign
    var exponent: Int = value.exponent
    var mantissa = value.mantissa

    if (exponent == sourceType.exponent.overMax) {
        return makeQNaNOrInfinityResult(
            sourceType = sourceType,
            targetType = targetType,
            sign = sign,
            mantissa = mantissa,
        )
    }

    if (exponent == sourceType.exponent.underMin) {
        if (mantissa == sourceType.mantissa.min) {
            return makeZeroResult(sign = sign, targetType = targetType)
        }
        val (normExponent, normMantissa) = normalizeSubnormalMantissa(
            type = sourceType,
            mantissa = mantissa,
        )
        exponent = normExponent
        mantissa = normMantissa

        // Removing the implicit leading bit because newValue won't trim it for you.
        mantissa -= (sourceType.bitsType.ONE shl sourceType.mantissa.bits)
    }

    val shift = targetType.mantissa.bits - sourceType.mantissa.bits
    val newMantissa = targetType.bitsType.fromValue(mantissa) shl shift

    return targetType.newValue(
        sign = sign,
        exponent = exponent,
        mantissa = newMantissa,
    )
}

/**
 * Converts a floating point value from one floating point format to another.
 *
 * The gist of how this works was somewhat inspired by
 * [Berkeley SoftFloat](https://www.jhauser.us/arithmetic/SoftFloat.html).
 *
 * However, their code structures floating point values quite differently to my own.
 * Theirs is geared toward performance, mine towards readability.
 * Theirs uses raw, biased exponent values, mine the unbiased values.
 * Theirs hard-coded magic numbers between each pair of formats, mine
 * generalizes the logic and does not use magic numbers.
 * As a result of all this, my code ends up being quite different.
 * I really only ended up using their code as a reference for correct
 * behavior.
 *
 * Whether the value you get back is exactly the same value you put in
 * depends on:
 * - the size of the target format relative to the source format, and
 * - how many bits are actually used in the input value.
 *
 * @param sourceType the source floating point type.
 * @param targetType the target floating point type.
 * @param value a value of the source type.
 * @return a value of the target type.
 */
internal fun <SF : AbstractBinaryFloat<SF, SB>, SB : UnsignedInt<SB>, TF : AbstractBinaryFloat<TF, TB>, TB : UnsignedInt<TB>> convertBetween(
    sourceType: BinaryFloatingPointCompanion<SF, SB>,
    targetType: BinaryFloatingPointCompanion<TF, TB>,
    value: AbstractBinaryFloat<SF, SB>,
): TF = when {
    // Narrowing and widening conversions are different enough that each is handled separately.

    sourceType.mantissa.bits > targetType.mantissa.bits -> {
        check(sourceType.exponent.bits > targetType.exponent.bits)
        convertNarrowing(sourceType = sourceType, targetType = targetType, value = value)
    }

    sourceType.mantissa.bits < targetType.mantissa.bits -> {
        check(sourceType.exponent.bits < targetType.exponent.bits)
        convertWidening(sourceType = sourceType, targetType = targetType, value = value)
    }

    else -> {
        error("We should not be getting here, types converting to themselves should return `this`!")
    }
}
