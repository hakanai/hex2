package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.binary.util.Wrapper
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8.Companion.wrap
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Wrapper for [UShort] implementing [UnsignedInt].
 */
@JvmInline
value class UInt16 private constructor(private val rawValue: UShort) :
    UnsignedInt<UInt16>, UnsignedIntConversions, Wrapper<UInt16, UShort> {

    override fun plus(other: UInt16): UInt16 = (unwrap() + other.unwrap()).toUShort().wrap()
    override fun minus(other: UInt16): UInt16 = (unwrap() - other.unwrap()).toUShort().wrap()
    override fun times(other: UInt16): UInt16 = (unwrap() * other.unwrap()).toUShort().wrap()
    override fun div(other: UInt16): UInt16 = (unwrap() / other.unwrap()).toUShort().wrap()
    override fun rem(other: UInt16): UInt16 = (unwrap() % other.unwrap()).toUShort().wrap()
    override fun floorDiv(other: UInt16): UInt16 = unwrap().floorDiv(other.unwrap()).toUShort().wrap()
    override fun mod(other: UInt16): UInt16 = unwrap().mod(other.unwrap()).wrap()

    override fun and(other: UInt16): UInt16 = (unwrap() and other.unwrap()).wrap()
    override fun or(other: UInt16): UInt16 = (unwrap() or other.unwrap()).wrap()
    override fun xor(other: UInt16): UInt16 = (unwrap() xor other.unwrap()).wrap()
    override fun inv(): UInt16 = unwrap().inv().wrap()

    override fun shl(bitCount: Int): UInt16 = unwrap().toUInt().shl(bitCount).toUShort().wrap()
    override fun shr(bitCount: Int): UInt16 = unwrap().toUInt().shr(bitCount).toUShort().wrap()

    override fun countLeadingZeroBits(): Int = unwrap().countLeadingZeroBits()
    override fun countTrailingZeroBits(): Int = unwrap().countTrailingZeroBits()
    override fun countOneBits(): Int = unwrap().countOneBits()
    override fun takeHighestOneBit(): UInt16 = unwrap().takeHighestOneBit().wrap()
    override fun takeLowestOneBit(): UInt16 = unwrap().takeLowestOneBit().wrap()

    override fun toUInt8(): UInt8 = unwrap().toUByte().wrap()
    override fun toUInt16(): UInt16 = this
    override fun toUInt32(): UInt32 = unwrap().toUInt().wrap()
    override fun toUInt64(): UInt64 = unwrap().toULong().wrap()
    override fun toUInt128(): UInt128 = unwrap().toUInt128()

    override fun toByte(): Byte = unwrap().toByte()
    override fun toUByte(): UByte = unwrap().toUByte()
    override fun toShort(): Short = unwrap().toShort()
    override fun toUShort(): UShort = unwrap()
    override fun toInt(): Int = unwrap().toInt()
    override fun toUInt(): UInt = unwrap().toUInt()
    override fun toLong(): Long = unwrap().toLong()
    override fun toULong(): ULong = unwrap().toULong()

    override fun toHexString(hexFormat: HexFormat): String = unwrap().toHexString(hexFormat)
    override fun toString(radix: Int): String = unwrap().toString(radix)
    override fun toString(): String = defaultToString()

    override fun compareTo(other: UInt16): Int = unwrap().compareTo(other.unwrap())

    override fun unwrap(): UShort = rawValue

    companion object : UnsignedInt.Companion<UInt16>, Wrapper.Companion<UInt16, UShort> {
        override val SIZE_BYTES: Int get() = UShort.SIZE_BYTES
        override val SIZE_BITS: Int get() = UShort.SIZE_BITS
        override val MIN_VALUE = UShort.MIN_VALUE.wrap()
        override val MAX_VALUE = UShort.MAX_VALUE.wrap()
        override val ZERO: UInt16 get() = 0U.toUShort().wrap()
        override val ONE: UInt16 get() = 1U.toUShort().wrap()

        override fun fromValue(value: Any): UInt16 = when (value) {
            is Int -> value.toUShort().wrap()
            is UnsignedIntConversions -> value.toUInt16()
            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
        }

        override fun fromString(string: String, radix: Int): UInt16 = string.toUShort(radix = radix).wrap()
        override fun tryFromString(string: String, radix: Int): UInt16? = string.toUShortOrNull(radix = radix)?.wrap()

        override fun UShort.wrap() = UInt16(rawValue = this)
    }
}