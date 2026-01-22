package garden.ephemeral.hex.interpreters.numbers.floats

import garden.ephemeral.hex.interpreters.numbers.SimpleNumericValue
import garden.ephemeral.hex.interpreters.numbers.floats.types.AbstractBinaryFloat
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * An implementation of [FloatingPointValue] where the value is just passed in.
 *
 * @param F the type of the contained floating point value.
 * @param length the length of the value in bytes.
 * @param value the contained numeric value.
 */
open class SimpleFloatingPointValue<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> protected constructor(
    length: Long,
    value: F,
) : SimpleNumericValue<F>(length, value), FloatingPoint<B> by value {

    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        super.dumpDiagnostics(add)
        // TODO: Consider whether to always show these, or whether to handle
        //       NaNs, infinities, zeroes differently.
        add("sign", sign)
        add("exponent", exponent)
        add("mantissa", mantissa)
    }
}
