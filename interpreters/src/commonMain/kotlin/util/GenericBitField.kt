package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.binary.util.requirePositive

/**
 * Holds a bit mask and shift count, with a convenience method to evaluate those
 * for a packed unsigned value.
 *
 * Useful for computing fields which are at specific bit offsets inside a larger value.
 *
 * Handles values of different types by accepting a [UnsignedOperations] instance,
 * which all bit arithmetic is delegated to.
 *
 * @property shift the number of bits to shift to get this field.
 * @property numBits the number of bits included in this field.
 * @property ops the bitwise operations implementation for values of type `B`.
 * @param B the type of value supported by the bit field.
 */
internal class GenericBitField<B : Comparable<B>> private constructor(
    override val shift: Int,
    override val numBits: Int,
    private val ops: UnsignedOperations<B>,
) : BitField<B>, UnsignedOperations<B> by ops {
    override val mask: B = (one shl numBits) - one
    override val maskInPlace: B = mask shl shift

    init {
        println("*** shift = $shift\n" +
                "    numBits = $numBits\n" +
                "    mask = ${mask.genericToString(16)}\n" +
                "    maskInPlace = ${maskInPlace.genericToString(16)}")
    }

    // TODO: Rename to unpack?
    override fun evaluate(value: B): B = (value shr shift) and mask

    override fun pack(value: B): B {
        require(value in zero..mask) {
            val value16 = "0x${value.genericToString(radix = 16)}"
            val mask16 = "0x${mask.genericToString(radix = 16)}"
            "Value $value16 is out of range for this bit field! (0..$mask16)"
        }
        return value shl shift
    }

    override fun next(numBits: Int): GenericBitField<B> {
        requirePositive(value = numBits, name = "numBits")
        require(shift + this.numBits + numBits <= bitSize) {
            "Requested a field with $numBits, but we have already used " +
                    "${shift + this.numBits} of the available $bitSize!"
        }
        return GenericBitField(shift = this.shift + this.numBits, numBits = numBits, ops = ops)
    }

    companion object {
        /**
         * Creates a bit field which contains the lowest `numBits` bits of an unsigned value.
         *
         * Bit fields for the following fields can be created by calling [next]
         * on the returned instance.
         * 
         * @param numBits the number of bits.
         * @return the bit field.
         * @see [next]
         */
        @JvmStatic
        fun <B : Comparable<B>> lowest(numBits: Int, ops: UnsignedOperations<B>): GenericBitField<B> {
            requirePositive(value = numBits, name = "numBits")
            require(numBits <= ops.bitSize) {
                "Requested a field with $numBits, but that is more than " +
                        "the available ${ops.bitSize}!"
            }
            return GenericBitField(shift = 0, numBits = numBits, ops = ops)
        }
    }
}
