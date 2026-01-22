package garden.ephemeral.hex.interpreters.numbers.floats

import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Abstracted properties for accessing the components of a floating point value.
 *
 * Extracted from [FloatingPointValue] so that we can use it in other places.
 *
 * @param B the unsigned type of the same bit size, used to store the packed bits.
 */
interface FloatingPoint<B : UnsignedInt<B>> {
    /**
     * The sign. Either 0 or 1.
     */
    val sign: Int

    /**
     * The exponent, biased value.
     */
    val exponent: Int

    /**
     * The mantissa. Minus the leading `1.`.
     */
    val mantissa: B

    /**
     * The overall type of the value.
     *
     * @return
     */
    val kind: Kind

    /**
     * A breakdown of the different patterns a floating point value can have.
     */
    enum class Kind {
        Normal,
        Subnormal,
        Zero,
        Infinity,
        NaN,
    }
}
