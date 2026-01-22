package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.interpreters.numbers.integers.types.PrimitiveConversions

/**
 * Abstraction of operations on an unsigned integer type.
 *
 * Allows code sharing between implementations against different unsigned integer types,
 * because Kotlin has no shared interface between them.
 *
 * Basically works around Kotlin having no shared abstraction between all its
 * primitive types.
 */
interface UnsignedInt<U : UnsignedInt<U>> :
    AdditionOps<U>,
    SubtractionOps<U>,
    MultiplicationOps<U>,
    DivisionOps<U>,
    BitwiseBooleanOps<U>,
    BitShiftOps<U>,
    BitCountOps<U>,
    PrimitiveConversions,
    Comparable<U> {

    /**
     * Converts to a hex string.
     *
     * @param hexFormat the format to use. Defaults to [HexFormat.Default].
     * @return the hex string.
     */
    fun toHexString(hexFormat: HexFormat = HexFormat.Default): String

    /**
     * Implementations are expected to implement the default `toString` by delegating to this method.
     */
    fun defaultToString(): String = toHexString(HexFormat { number { prefix = "0x" }})

    /**
     * Converts to string.
     *
     * @param radix the radix to use. Note that this has no default value, because giving it
     *   a default value would cause this method to clash with the default [toString].
     */
    fun toString(radix: Int): String

    /**
     * Values in this interface are named like constants because this interface is intended to be implemented
     * by companion objects, where that is the usual convention.
     */
    @Suppress("PropertyName")
    interface Companion<B : UnsignedInt<B>> {
        /**
         * The number of bytes in a [B] value.
         */
        val SIZE_BYTES: Int

        /**
         * The number of bits in a [B] value.
         */
        val SIZE_BITS: Int

        /**
         * Constant for the minimum value this type can have
         * (always the same as `ZERO`, for an unsigned type.)
         */
        val MIN_VALUE: B

        /**
         * Constant for the maximum value a UInt128 can have.
         */
        val MAX_VALUE: B

        /**
         * A literal value of 0 for this type.
         */
        val ZERO: B

        /**
         * A literal value of 1 for this type.
         */
        val ONE: B

        /**
         * Creates a lowest-bits bit field, like the `lowest` method on a `___BitField`
         * class, but generic.
         */
        fun lowestBits(numBits: Int): BitField<B> = GenericBitField.lowestBits(numBits = numBits, bitsType = this)

        /**
         * Converts a value to this type.
         *
         * Should support, at a minimum, all the other implementations of this interface, plus `Int`.
         */
        fun fromValue(value: Any): B

        /**
         * Parses the value from a string in the given radix, returning it in this type.
         *
         * @param string the string to parse.
         * @param radix the radix to use. Defaults to 10.
         * @return the parsed result.
         * @throws IllegalArgumentException if the input cannot be parsed.
         */
        fun fromString(string: String, radix: Int = 10): B

        /**
         * Parses the value from a string in the given radix, returning it in this type.
         *
         * @param string the string to parse.
         * @param radix the radix to use. Defaults to 10.
         * @return the parsed result, or `null` if the input cannot be parsed.
         */
        fun tryFromString(string: String, radix: Int = 10): B?

    }

//    object OnUByte : UnsignedInt<UByte> {
//        override val bitSize = 8
//        override val zero = 0U.toUByte()
//        override val one = 1U.toUByte()
//
//        override fun UByte.plus(other: UByte): UByte = (this + other).toUByte()
//        override fun UByte.minus(other: UByte): UByte = (this - other).toUByte()
//
//        // UByte still lacks shift and mask operations, so we convert up and back down.
//        override fun UByte.shl(bitCount: Int): UByte = (toUInt() shl bitCount).toUByte()
//        override fun UByte.shr(bitCount: Int): UByte = (toUInt() shr bitCount).toUByte()
//        override fun UByte.and(other: UByte): UByte = this and other
//        override fun UByte.or(other: UByte): UByte = this or other
//        override fun UByte.xor(other: UByte): UByte = this xor other
//
//        override fun UByte.countLeadingZeroBits(): Int = countLeadingZeroBitsImpl()
//        override fun UByte.countTrailingZeroBits(): Int = countTrailingZeroBitsImpl()
//        override fun UByte.countOneBits(): Int = countOneBitsImpl()
//        override fun UByte.takeHighestOneBit(): UByte = takeHighestOneBitImpl()
//        override fun UByte.takeLowestOneBit(): UByte = takeLowestOneBitImpl()
//
//        override fun UByte.toInt(): Int = toInt()
//
//        override fun Any.toGenericUInt(): UByte = when (this) {
//            is Int -> toUByte()
//            is UByte -> this
//            is UShort -> toUByte()
//            is UInt -> toUByte()
//            is ULong -> toUByte()
//            is UInt128 -> toUByte()
//            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
//        }
//
//        override fun UByte.toString(radix: Int): String = this.toString(radix = radix)
//        override fun String.toGenericUInt(radix: Int): UByte = this.toUByte(radix)
//        override fun String.toGenericUIntOrNull(radix: Int): UByte? = this.toUByteOrNull(radix)
//    }
//
//    object OnUShort : UnsignedInt<UShort> {
//        override val bitSize = 16
//        override val zero = 0U.toUShort()
//        override val one = 1U.toUShort()
//
//        override fun UShort.plus(other: UShort): UShort = (this + other).toUShort()
//        override fun UShort.minus(other: UShort): UShort = (this - other).toUShort()
//
//        // UShort still lacks shift and mask operations, so we convert up and back down.
//        override fun UShort.shl(bitCount: Int): UShort = (toUInt() shl bitCount).toUShort()
//        override fun UShort.shr(bitCount: Int): UShort = (toUInt() shr bitCount).toUShort()
//        override fun UShort.and(other: UShort): UShort = this and other
//        override fun UShort.or(other: UShort): UShort = this or other
//        override fun UShort.xor(other: UShort): UShort = this xor other
//
//        override fun UShort.countLeadingZeroBits(): Int = countLeadingZeroBitsImpl()
//        override fun UShort.countTrailingZeroBits(): Int = countTrailingZeroBitsImpl()
//        override fun UShort.countOneBits(): Int = countOneBitsImpl()
//        override fun UShort.takeHighestOneBit(): UShort = takeHighestOneBitImpl()
//        override fun UShort.takeLowestOneBit(): UShort = takeLowestOneBitImpl()
//
//        override fun UShort.toInt(): Int = toInt()
//
//        override fun Any.toGenericUInt(): UShort = when (this) {
//            is Int -> toUShort()
//            is UByte -> toUShort()
//            is UShort -> this
//            is UInt -> toUShort()
//            is ULong -> toUShort()
//            is UInt128 -> toUShort()
//            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
//        }
//
//        override fun UShort.toString(radix: Int): String = this.toString(radix = radix)
//        override fun String.toGenericUInt(radix: Int): UShort = this.toUShort(radix)
//        override fun String.toGenericUIntOrNull(radix: Int): UShort? = this.toUShortOrNull(radix)
//    }
//
//    object OnUInt : UnsignedInt<UInt> {
//        override val bitSize = 32
//        override val zero = 0U
//        override val one = 1U
//
//        override fun UInt.plus(other: UInt): UInt = this + other
//        override fun UInt.minus(other: UInt): UInt = this - other
//
//        override fun UInt.shl(bitCount: Int): UInt = this shl bitCount
//        override fun UInt.shr(bitCount: Int): UInt = this shr bitCount
//        override fun UInt.and(other: UInt): UInt = this and other
//        override fun UInt.or(other: UInt): UInt = this or other
//        override fun UInt.xor(other: UInt): UInt = this xor other
//
//        override fun UInt.countLeadingZeroBits(): Int = countLeadingZeroBitsImpl()
//        override fun UInt.countTrailingZeroBits(): Int = countTrailingZeroBitsImpl()
//        override fun UInt.countOneBits(): Int = countOneBitsImpl()
//        override fun UInt.takeHighestOneBit(): UInt = takeHighestOneBitImpl()
//        override fun UInt.takeLowestOneBit(): UInt = takeLowestOneBitImpl()
//
//        override fun UInt.toInt(): Int = toInt()
//
//        override fun Any.toGenericUInt(): UInt = when (this) {
//            is Int -> toUInt()
//            is UByte -> toUInt()
//            is UShort -> toUInt()
//            is UInt -> this
//            is ULong -> toUInt()
//            is UInt128 -> toUInt()
//            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
//        }
//
//        override fun UInt.toString(radix: Int): String = this.toString(radix = radix)
//        override fun String.toGenericUInt(radix: Int): UInt = this.toUInt(radix)
//        override fun String.toGenericUIntOrNull(radix: Int): UInt? = this.toUIntOrNull(radix)
//    }
//
//    object OnULong : UnsignedInt<ULong> {
//        override val bitSize = 64
//        override val zero = 0UL
//        override val one = 1UL
//
//        override fun ULong.plus(other: ULong): ULong = this + other
//        override fun ULong.minus(other: ULong): ULong = this - other
//
//        override fun ULong.shl(bitCount: Int): ULong = this shl bitCount
//        override fun ULong.shr(bitCount: Int): ULong = this shr bitCount
//        override fun ULong.and(other: ULong): ULong = this and other
//        override fun ULong.or(other: ULong): ULong = this or other
//        override fun ULong.xor(other: ULong): ULong = this xor other
//
//        override fun ULong.countLeadingZeroBits(): Int = countLeadingZeroBitsImpl()
//        override fun ULong.countTrailingZeroBits(): Int = countTrailingZeroBitsImpl()
//        override fun ULong.countOneBits(): Int = countOneBitsImpl()
//        override fun ULong.takeHighestOneBit(): ULong = takeHighestOneBitImpl()
//        override fun ULong.takeLowestOneBit(): ULong = takeLowestOneBitImpl()
//
//        override fun ULong.toInt(): Int = toInt()
//
//        override fun Any.toGenericUInt(): ULong = when (this) {
//            is Int -> toULong()
//            is UByte -> toULong()
//            is UShort -> toULong()
//            is UInt -> toULong()
//            is ULong -> this
//            is UInt128 -> toULong()
//            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
//        }
//
//        override fun ULong.toString(radix: Int): String = this.toString(radix = radix)
//        override fun String.toGenericUInt(radix: Int): ULong = this.toULong(radix)
//        override fun String.toGenericUIntOrNull(radix: Int): ULong? = this.toULongOrNull(radix)
//    }
//
//    object OnUInt128 : UnsignedInt<UInt128> {
//        override val bitSize = 128
//        override val zero = UInt128.ZERO
//        override val one = UInt128.ONE
//
//        override fun UInt128.plus(other: UInt128): UInt128 = this + other
//        override fun UInt128.minus(other: UInt128): UInt128 = this - other
//
//        override fun UInt128.shl(bitCount: Int): UInt128 = this shl bitCount
//        override fun UInt128.shr(bitCount: Int): UInt128 = this shr bitCount
//        override fun UInt128.and(other: UInt128): UInt128 = this and other
//        override fun UInt128.or(other: UInt128): UInt128 = this or other
//        override fun UInt128.xor(other: UInt128): UInt128 = this xor other
//
//        override fun UInt128.countLeadingZeroBits(): Int = countLeadingZeroBitsImpl()
//        override fun UInt128.countTrailingZeroBits(): Int = countTrailingZeroBitsImpl()
//        override fun UInt128.countOneBits(): Int = countOneBitsImpl()
//        override fun UInt128.takeHighestOneBit(): UInt128 = takeHighestOneBitImpl()
//        override fun UInt128.takeLowestOneBit(): UInt128 = takeLowestOneBitImpl()
//
//        override fun UInt128.toInt(): Int = toInt()
//
//        override fun Any.toGenericUInt(): UInt128 = when (this) {
//            is Int -> toUInt128()
//            is UByte -> toUInt128()
//            is UShort -> toUInt128()
//            is UInt -> toUInt128()
//            is ULong -> toUInt128()
//            is UInt128 -> this
//            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
//        }
//
//        override fun UInt128.toString(radix: Int): String = this.toString(radix = radix)
//        override fun String.toGenericUInt(radix: Int): UInt128 = this.toUInt128Impl(radix)
//        override fun String.toGenericUIntOrNull(radix: Int): UInt128? = this.toUInt128OrNull(radix)
//    }
}
