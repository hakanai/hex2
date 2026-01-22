package garden.ephemeral.hex.interpreters.numbers.floats

import garden.ephemeral.hex.interpreters.numbers.NumericValue
import garden.ephemeral.hex.interpreters.numbers.floats.types.AbstractBinaryFloat
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * A numeric value which is a floating point value.
 *
 * Such values can be decomposed into sign, exponent, and mantissa.
 *
 * @param F the type of the contained floating point value.
 * @param B the unsigned type of the same bit size, used to store the packed bits.
 */
interface FloatingPointValue<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> :
    NumericValue<F>, FloatingPoint<B>
