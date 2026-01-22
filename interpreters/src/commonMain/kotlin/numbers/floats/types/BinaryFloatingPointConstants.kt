package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Interface defining the standard set of constants available for any binary floating-point format.
 *
 * Though this is an interface, the values are named like constants because the intent
 * is for this interface to be implemented by the respective companion object for each
 * type of floating point value.
 *
 * @param F the type of the floating point values.
 * @param B the unsigned type used to pack values of this format.
 */
@Suppress("PropertyName")
interface BinaryFloatingPointConstants<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> {
    /**
     * Constant for a canonical NaN.
     *
     * It's a quiet NaN with the highest mantissa bit set, and the rest of the mantissa cleared.
     */
    val CANONICAL_NAN: F

    /**
     * Constant for +Infinity.
     */
    val POSITIVE_INFINITY: F

    /**
     * Constant for -Infinity.
     */
    val NEGATIVE_INFINITY: F

    /**
     * Constant for +0.
     */
    val POSITIVE_ZERO: F

    /**
     * Constant for -0.
     */
    val NEGATIVE_ZERO: F

    /**
     * Constant for 1.0.
     *
     * The mantissa is all zero, but the leading 1 bit makes it 1.0.
     * The exponent is the exponent bias, which means it's times 2⁰ (=1).
     */
    val POSITIVE_ONE: F

    /**
     * Constant for -1.0.
     */
    val NEGATIVE_ONE: F

    /**
     * The difference between 1.0 and the next value representable by the same kind of floating-point.
     */
    val EPSILON: F

    /**
     * Constant for the maximum positive finite value.
     */
    val MAX_VALUE: F

    /**
     * Constant for the maximum _negative_ finite value.
     */
    val MAX_NEGATIVE_VALUE: F

    /**
     * Constant for the smallest positive normal value.
     */
    val MIN_NORMAL: F

    /**
     * Constant for the smallest positive non-zero value.
     */
    val MIN_VALUE: F

}

private class BinaryFloatingPointConstantsImpl<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>>(
    format: BinaryFloatingPointFormat<F, B>,
) : BinaryFloatingPointConstants<F, B> {
    override val CANONICAL_NAN = format.newValue(
        sign = 0,
        exponent = format.exponent.overMax,
        mantissa = format.bitsType.ONE shl (format.mantissa.field.numBits - 1),
    )

    override val POSITIVE_INFINITY = format.newValue(
        sign = 0,
        exponent = format.exponent.overMax,
        mantissa = format.mantissa.min,
    )

    override val NEGATIVE_INFINITY = format.newValue(
        sign = 1,
        exponent = format.exponent.overMax,
        mantissa = format.mantissa.min,
    )

    override val POSITIVE_ZERO = format.newValue(
        sign = 0,
        exponent = format.exponent.underMin,
        mantissa = format.mantissa.min,
    )

    override val NEGATIVE_ZERO = format.newValue(
        sign = 1,
        exponent = format.exponent.underMin,
        mantissa = format.mantissa.min,
    )

    override val POSITIVE_ONE = format.newValue(
        sign = 0,
        exponent = 0,
        mantissa = format.mantissa.min,
    )

    override val NEGATIVE_ONE = format.newValue(
        sign = 1,
        exponent = 0,
        mantissa = format.mantissa.min,
    )

    override val EPSILON = format.newValue(
        sign = 0,
        exponent = -format.mantissa.bits,
        mantissa = format.mantissa.min,
    )

    override val MAX_VALUE = format.newValue(
        sign = 0,
        exponent = format.exponent.max,
        mantissa = format.mantissa.max,
    )

    override val MAX_NEGATIVE_VALUE = format.newValue(
        sign = 1,
        exponent = format.exponent.max,
        mantissa = format.mantissa.max,
    )

    override val MIN_NORMAL = format.newValue(
        sign = 0,
        exponent = format.exponent.min,
        mantissa = format.mantissa.min,
    )

    override val MIN_VALUE = format.newValue(
        sign = 0,
        exponent = format.exponent.underMin,
        mantissa = format.bitsType.ONE,
    )
}

private class LazyBinaryFloatingPointConstantsImpl<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>>(
    format: BinaryFloatingPointFormat<F, B>,
) : BinaryFloatingPointConstants<F, B> {
    private val realDelegate: BinaryFloatingPointConstants<F, B> by lazy { BinaryFloatingPointConstantsImpl(format) }

    // I wasn't able to find a way to do this lazy delegation without writing it manually. Thanks, Kotlin!
    override val CANONICAL_NAN: F get() = realDelegate.CANONICAL_NAN
    override val POSITIVE_INFINITY: F get() = realDelegate.POSITIVE_INFINITY
    override val NEGATIVE_INFINITY: F get() = realDelegate.NEGATIVE_INFINITY
    override val POSITIVE_ZERO: F get() = realDelegate.POSITIVE_ZERO
    override val NEGATIVE_ZERO: F get() = realDelegate.NEGATIVE_ZERO
    override val POSITIVE_ONE: F get() = realDelegate.POSITIVE_ONE
    override val NEGATIVE_ONE: F get() = realDelegate.NEGATIVE_ONE
    override val EPSILON: F get() = realDelegate.EPSILON
    override val MAX_VALUE: F get() = realDelegate.MAX_VALUE
    override val MAX_NEGATIVE_VALUE: F get() = realDelegate.MAX_NEGATIVE_VALUE
    override val MIN_NORMAL: F get() = realDelegate.MIN_NORMAL
    override val MIN_VALUE: F get() = realDelegate.MIN_VALUE
}

/**
 * Creates an implementation of [BinaryFloatingPointConstants] for a given format.
 *
 * @param F the type of the floating point values.
 * @param B an unsigned type of the same bit size, used to store the packed bits.
 * @param format the format.
 * @return the constants.
 */
internal fun <F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> BinaryFloatingPointConstants(
    format: BinaryFloatingPointFormat<F, B>,
): BinaryFloatingPointConstants<F, B> = LazyBinaryFloatingPointConstantsImpl(format)
