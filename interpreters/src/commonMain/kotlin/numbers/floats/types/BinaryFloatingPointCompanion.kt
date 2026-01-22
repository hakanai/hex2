package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Interface that companion objects on floating point types implement.
 */
interface BinaryFloatingPointCompanion<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> :
    BinaryFloatingPointFormat<F, B>,
    BinaryFloatingPointConstants<F, B>

private class BinaryFloatingPointCompanionImpl<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>>(
    format: BinaryFloatingPointFormat<F, B>,
    constants: BinaryFloatingPointConstants<F, B>,
) : BinaryFloatingPointCompanion<F, B>,
    BinaryFloatingPointFormat<F, B> by format,
    BinaryFloatingPointConstants<F, B> by constants

/**
 * Creates a [BinaryFloatingPointCompanion]
 *
 * @param F the type of the floating point values.
 * @param B an unsigned type of the same bit size, used to store the packed bits.
 */
fun <F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> BinaryFloatingPointCompanion(
    name: String,
    fromBits: (bits: B) -> F,
    mantissaBits: Int,
    exponentBits: Int,
    bitsType: UnsignedInt.Companion<B>,
): BinaryFloatingPointCompanion<F, B> {
    val format = BinaryFloatingPointFormat(name, fromBits, mantissaBits, exponentBits, bitsType)
    val constants = BinaryFloatingPointConstants(format)
    return BinaryFloatingPointCompanionImpl(format, constants)
}
