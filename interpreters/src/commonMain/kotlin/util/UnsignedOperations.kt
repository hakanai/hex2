package garden.ephemeral.hex.interpreters.util

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.toUInt128
import garden.ephemeral.hex.interpreters.numbers.integers.types.toUInt128OrNull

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
    infix fun B.xor(other: B): B

    /**
     * Creates a lowest-bits bit field, like the `lowest` method on a `___BitField`
     * class, but generic.
     */
    fun lowest(numBits: Int): BitField<B> = GenericBitField.lowest(numBits = numBits, ops = this)

    // Conversions to/from int for small value conversions.
    fun B.toInt(): Int
    fun Int.toGenericUInt(): B

    // Conversions to/from string. Can't call it toString because it would clash
    // with toString on this object itself
    fun B.genericToString(radix: Int): String
    fun String.toGenericUInt(radix: Int): B
    fun String.toGenericUIntOrNull(radix: Int): B?

    object OnUByte : UnsignedOperations<UByte> {
        override val bitSize = 8
        override val zero = 0U.toUByte()
        override val one = 1U.toUByte()

        override fun UByte.plus(other: UByte): UByte = (this + other).toUByte()
        override fun UByte.minus(other: UByte): UByte = (this - other).toUByte()

        // UByte still lacks shift and mask operations, so we convert up and back down.
        override fun UByte.shl(bitCount: Int): UByte = (toUInt() shl bitCount).toUByte()
        override fun UByte.shr(bitCount: Int): UByte = (toUInt() shr bitCount).toUByte()
        override fun UByte.and(other: UByte): UByte = this and other
        override fun UByte.or(other: UByte): UByte = this or other
        override fun UByte.xor(other: UByte): UByte = this xor other

        override fun UByte.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UByte = toUByte()

        override fun UByte.genericToString(radix: Int): String = this.toString(radix = radix)
        override fun String.toGenericUInt(radix: Int): UByte = this.toUByte(radix)
        override fun String.toGenericUIntOrNull(radix: Int): UByte? = this.toUByteOrNull(radix)
    }

    object OnUShort : UnsignedOperations<UShort> {
        override val bitSize = 16
        override val zero = 0U.toUShort()
        override val one = 1U.toUShort()

        override fun UShort.plus(other: UShort): UShort = (this + other).toUShort()
        override fun UShort.minus(other: UShort): UShort = (this - other).toUShort()

        // UShort still lacks shift and mask operations, so we convert up and back down.
        override fun UShort.shl(bitCount: Int): UShort = (toUInt() shl bitCount).toUShort()
        override fun UShort.shr(bitCount: Int): UShort = (toUInt() shr bitCount).toUShort()
        override fun UShort.and(other: UShort): UShort = this and other
        override fun UShort.or(other: UShort): UShort = this or other
        override fun UShort.xor(other: UShort): UShort = this xor other

        override fun UShort.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UShort = toUShort()

        override fun UShort.genericToString(radix: Int): String = this.toString(radix = radix)
        override fun String.toGenericUInt(radix: Int): UShort = this.toUShort(radix)
        override fun String.toGenericUIntOrNull(radix: Int): UShort? = this.toUShortOrNull(radix)
    }

    object OnUInt : UnsignedOperations<UInt> {
        override val bitSize = 32
        override val zero = 0U
        override val one = 1U

        override fun UInt.plus(other: UInt): UInt = this + other
        override fun UInt.minus(other: UInt): UInt = this - other

        override fun UInt.shl(bitCount: Int): UInt = this shl bitCount
        override fun UInt.shr(bitCount: Int): UInt = this shr bitCount
        override fun UInt.and(other: UInt): UInt = this and other
        override fun UInt.or(other: UInt): UInt = this or other
        override fun UInt.xor(other: UInt): UInt = this xor other

        override fun UInt.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UInt = toUInt()

        override fun UInt.genericToString(radix: Int): String = this.toString(radix = radix)
        override fun String.toGenericUInt(radix: Int): UInt = this.toUInt(radix)
        override fun String.toGenericUIntOrNull(radix: Int): UInt? = this.toUIntOrNull(radix)
    }

    object OnULong : UnsignedOperations<ULong> {
        override val bitSize = 64
        override val zero = 0UL
        override val one = 1UL

        override fun ULong.plus(other: ULong): ULong = this + other
        override fun ULong.minus(other: ULong): ULong = this - other

        override fun ULong.shl(bitCount: Int): ULong = this shl bitCount
        override fun ULong.shr(bitCount: Int): ULong = this shr bitCount
        override fun ULong.and(other: ULong): ULong = this and other
        override fun ULong.or(other: ULong): ULong = this or other
        override fun ULong.xor(other: ULong): ULong = this xor other

        override fun ULong.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): ULong = toULong()

        override fun ULong.genericToString(radix: Int): String = this.toString(radix = radix)
        override fun String.toGenericUInt(radix: Int): ULong = this.toULong(radix)
        override fun String.toGenericUIntOrNull(radix: Int): ULong? = this.toULongOrNull(radix)
    }

    object OnUInt128 : UnsignedOperations<UInt128> {
        override val bitSize = 128
        override val zero = UInt128.ZERO
        override val one = UInt128.ONE

        override fun UInt128.plus(other: UInt128): UInt128 = this + other
        override fun UInt128.minus(other: UInt128): UInt128 = this - other

        override fun UInt128.shl(bitCount: Int): UInt128 = this shl bitCount
        override fun UInt128.shr(bitCount: Int): UInt128 = this shr bitCount
        override fun UInt128.and(other: UInt128): UInt128 = this and other
        override fun UInt128.or(other: UInt128): UInt128 = this or other
        override fun UInt128.xor(other: UInt128): UInt128 = this xor other

        override fun UInt128.toInt(): Int = toInt()
        override fun Int.toGenericUInt(): UInt128 = toUInt128()

        override fun UInt128.genericToString(radix: Int): String = this.toString(radix = radix)
        override fun String.toGenericUInt(radix: Int): UInt128 = this.toUInt128(radix)
        override fun String.toGenericUIntOrNull(radix: Int): UInt128? = this.toUInt128OrNull(radix)
    }
}
