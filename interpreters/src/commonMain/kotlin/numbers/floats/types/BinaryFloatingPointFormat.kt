package garden.ephemeral.hex.interpreters.numbers.floats.types

import garden.ephemeral.hex.binary.util.requireInRange
import garden.ephemeral.hex.interpreters.util.BitField
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Abstraction of binary floating point formats.
 *
 * @param F the type of the floating point values.
 * @param B an unsigned type of the same bit size, used to store the packed bits.
 */
interface BinaryFloatingPointFormat<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> {

    /**
     * The name of the format.
     */
    val name: String

    /**
     * The type used to store the bits for this format.
     */
    val bitsType: UnsignedInt.Companion<out B>

    interface MantissaData<B : UnsignedInt<B>> {
        val bits: Int
        val field: BitField<B>
        val min: B
        val max: B
    }

    val mantissa: MantissaData<B>

    interface ExponentData<B : UnsignedInt<B>> {
        val bits: Int
        val field: BitField<B>

        val biasedOverMax: B
        val biasedMax: B
        val biasedUnderMin: B
        val biasedMin: B

        fun applyBias(actualValue: Int): B
        fun removeBias(biasedValue: B): Int

        /**
         * Exponent value above [max], representing infinities and NaNs.
         * The largest value that can be stored in the field (`2.pow(exponentBits) - 1`),
         * but biased by the bias.
         */
        val overMax: Int get() = removeBias(biasedValue = biasedOverMax)

        /**
         * The max usable exponent value.
         * (The one value higher up is used for infinities and NaNs.)
         */
        val max: Int get() = removeBias(biasedValue = biasedMax)

        /**
         * The exponent value below [min] which represents zeroes and subnormals.
         * The smallest value that can be stored in the field (`0`), but biased by the bias.
         */
        val underMin: Int get() = removeBias(biasedValue = biasedUnderMin)

        /**
         * The min usable exponent value for normalized values.
         * (The one value lower down is used for zeroes and subnormal values.)
         */
        val min: Int get() = removeBias(biasedValue = biasedMin)
    }

    val exponent: ExponentData<B>

    interface SignData<B : UnsignedInt<B>> {
        val bits: Int
        val field: BitField<B>
    }

    val sign: SignData<B>

    /**
     * Creates an instance of this type of floating point value, from its
     * raw bit representation.
     *
     * (Similar to [Double.fromBits][Double.Companion.fromBits].)
     *
     * @param bits the raw bits.
     * @return the floating point value.
     */
    fun fromBits(bits: B): F

    /**
     * Creates an instance of this type of floating point value by packing
     * the given fields into the packed value.
     *
     * @param sign the sign value, 0 or 1.
     * @param exponent the exponent value. _With_ the bias applied, so it can be negative.
     * @param mantissa the mantissa value.
     * @return the floating point value.
     */
    fun newValue(sign: Int, exponent: Int, mantissa: B): F

    override fun toString(): String
}

private class BinaryFloatingPointFormatImpl<F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>>(
    override val name: String,
    fromBits: (bits: B) -> F,
    mantissaBits: Int,
    exponentBits: Int,
    override val bitsType: UnsignedInt.Companion<B>,
) : BinaryFloatingPointFormat<F, B> {
    private val fromBitsImpl = fromBits

    init {
        require(mantissaBits + exponentBits + 1 == bitsType.SIZE_BITS) {
            "$mantissaBits + $exponentBits + 1 != ${bitsType.SIZE_BITS}"
        }
    }

    inner class MantissaDataImpl(override val bits: Int) : BinaryFloatingPointFormat.MantissaData<B> {
        override val field = bitsType.lowestBits(numBits = bits)
        override val min: B = bitsType.ZERO
        override val max: B = field.mask
    }

    override val mantissa: BinaryFloatingPointFormat.MantissaData<B> = MantissaDataImpl(bits = mantissaBits)

    inner class ExponentDataImpl(override val bits: Int) : BinaryFloatingPointFormat.ExponentData<B> {
        override val field = mantissa.field.next(numBits = bits)

        private val bias = (field.mask shr 1).toInt()

        override val biasedOverMax: B = this.field.mask
        override val biasedMax: B = biasedOverMax - bitsType.ONE
        override val biasedUnderMin: B = bitsType.ZERO
        override val biasedMin: B = bitsType.ONE

        override fun applyBias(actualValue: Int): B = bitsType.fromValue(actualValue + bias)
        override fun removeBias(biasedValue: B): Int = biasedValue.toInt() - bias
    }

    override val exponent: BinaryFloatingPointFormat.ExponentData<B> = ExponentDataImpl(bits = exponentBits)

    inner class SignDataImpl : BinaryFloatingPointFormat.SignData<B> {
        override val bits = 1
        override val field = exponent.field.next(numBits = 1)
    }

    override val sign: BinaryFloatingPointFormat.SignData<B> = SignDataImpl()

    override fun fromBits(bits: B): F = fromBitsImpl(bits)

    override fun newValue(sign: Int, exponent: Int, mantissa: B): F {
        requireInRange(sign, 0..1, "sign")
        requireInRange(exponent, this.exponent.underMin..this.exponent.overMax, "exponent")
        requireInRange(mantissa, this.mantissa.min..this.mantissa.max, "mantissa")
        return fromBits(
            bits = this.sign.field.pack(bitsType.fromValue(sign)) or
                    this.exponent.field.pack(this.exponent.applyBias(actualValue = exponent)) or
                    this.mantissa.field.pack(mantissa)
        )
    }

    override fun toString(): String = name
}

/**
 * Creates an implementation of [BinaryFloatingPointFormat] with the given properties.
 *
 * @param F the type of the floating point values.
 * @param B an unsigned type of the same bit size, used to store the packed bits.
 * @param name the name of the format. Should match the name of the companion object, and the need to
 *   pass it in here is a workaround for our inability to determine it automatically by reflection.
 * @param fromBits a function to create the floating point value object from its bits.
 * @param mantissaBits the number of (explicitly stored) bits in the mantissa.
 * @param exponentBits the number of bits in the exponent.
 * @param bitsType an implementation of [UnsignedInt.Companion] matching type `B`.
 */
fun <F : AbstractBinaryFloat<F, B>, B : UnsignedInt<B>> BinaryFloatingPointFormat(
    name: String,
    fromBits: (bits: B) -> F,
    mantissaBits: Int,
    exponentBits: Int,
    bitsType: UnsignedInt.Companion<B>,
): BinaryFloatingPointFormat<F, B> = BinaryFloatingPointFormatImpl(
    name = name,
    fromBits = fromBits,
    mantissaBits = mantissaBits,
    exponentBits = exponentBits,
    bitsType = bitsType,
)
