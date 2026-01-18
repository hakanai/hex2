package garden.ephemeral.hex.interpreters.util

/**
 * Abstraction of operations on an unsigned integer type.
 *
 * Allows code sharing between implementations against different unsigned integer types,
 * because Kotlin has no shared interface between them.
 *
 * Basically works around Kotlin having no shared abstraction between all its
 * primitive types.
 */
interface UnsignedOperations<B : Comparable<B>> {
    /**
     * The number of bits in a [B] value.
     */
    val bitSize: Int

    /**
     * A literal value of 0 for the unsigned value.
     */
    val zero: B

    /**
     * A literal value of 1 for the unsigned value.
     */
    val one: B

    // Minimum operations to get anything done.
    operator fun B.plus(other: B): B
    operator fun B.minus(other: B): B
    infix fun B.shl(bitCount: Int): B
    infix fun B.shr(bitCount: Int): B
    infix fun B.and(other: B): B
    infix fun B.or(other: B): B

    /**
     * Creates a lowest-bits bit field, like the `lowest` method on a `___BitField`
     * class, but generic.
     */
    fun lowest(numBits: Int): BitField<B>

    // Conversions to/from int for small value conversions.
    fun B.toInt(): Int
    fun Int.toGenericUInt(): B

    object OfUByte : UnsignedOperations<UByte> {
        override val bitSize = 8
        override val zero = 0U.toUByte()
        override val one = 1U.toUByte()

        override fun UByte.plus(other: UByte): UByte = (this + other).toUByte()
        override fun UByte.minus(other: UByte): UByte = (this - other).toUByte()

        override fun UByte.shl(bitCount: Int): UByte = toUInt().shl(bitCount).toUByte()
        override fun UByte.shr(bitCount: Int): UByte = toUInt().shr(bitCount).toUByte()
        override fun UByte.and(other: UByte): UByte = this.and(other)
        override fun UByte.or(other: UByte): UByte = this.or(other)

        override fun lowest(numBits: Int): BitField<UByte> = GenericBitField.lowest(numBits = numBits, ops = this)

        override fun UByte.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UByte = toUByte()
    }

    object OfUShort : UnsignedOperations<UShort> {
        override val bitSize = 16
        override val zero = 0U.toUShort()
        override val one = 1U.toUShort()

        override fun UShort.plus(other: UShort): UShort = plus(other).toUShort()
        override fun UShort.minus(other: UShort): UShort = minus(other).toUShort()

        // UShort still lacks shift and mask operations, so we convert up and back down.
        override fun UShort.shl(bitCount: Int): UShort = toUInt().shl(bitCount).toUShort()
        override fun UShort.shr(bitCount: Int): UShort = toUInt().shr(bitCount).toUShort()
        override fun UShort.and(other: UShort): UShort = and(other)
        override fun UShort.or(other: UShort): UShort = or(other)

        override fun lowest(numBits: Int): BitField<UShort> = GenericBitField.lowest(numBits = numBits, ops = this)

        override fun UShort.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UShort = toUShort()
    }

    object OfUInt : UnsignedOperations<UInt> {
        override val bitSize = 32
        override val zero = 0U
        override val one = 1U

        override fun UInt.plus(other: UInt): UInt = plus(other)
        override fun UInt.minus(other: UInt): UInt = minus(other)

        override fun UInt.shl(bitCount: Int): UInt = shl(bitCount)
        override fun UInt.shr(bitCount: Int): UInt = shr(bitCount)
        override fun UInt.and(other: UInt): UInt = and(other)
        override fun UInt.or(other: UInt): UInt = or(other)

        override fun lowest(numBits: Int): BitField<UInt> = GenericBitField.lowest(numBits = numBits, ops = this)

        override fun UInt.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UInt = toUInt()
    }

    object OfULong : UnsignedOperations<ULong> {
        override val bitSize = 64
        override val zero = 0UL
        override val one = 1UL

        override fun ULong.plus(other: ULong): ULong = plus(other)
        override fun ULong.minus(other: ULong): ULong = minus(other)

        override fun ULong.shl(bitCount: Int): ULong = shl(bitCount)
        override fun ULong.shr(bitCount: Int): ULong = shr(bitCount)
        override fun ULong.and(other: ULong): ULong = and(other)
        override fun ULong.or(other: ULong): ULong = or(other)

        override fun lowest(numBits: Int): BitField<ULong> = GenericBitField.lowest(numBits = numBits, ops = this)

        override fun ULong.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): ULong = toULong()
    }
}
