package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.binary.util.Wrapper
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8.Companion.wrap
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Wrapper for [ULong] implementing [UnsignedInt].
 */
@JvmInline
value class UInt64 private constructor(private val rawValue: ULong) :
    UnsignedInt<UInt64>, UnsignedIntConversions, Wrapper<UInt64, ULong> {

    override fun plus(other: UInt64): UInt64 = (unwrap() + other.unwrap()).wrap()
    override fun minus(other: UInt64): UInt64 = (unwrap() - other.unwrap()).wrap()
    override fun times(other: UInt64): UInt64 = (unwrap() * other.unwrap()).wrap()
    override fun div(other: UInt64): UInt64 = (unwrap() / other.unwrap()).wrap()
    override fun rem(other: UInt64): UInt64 = (unwrap() % other.unwrap()).wrap()
    override fun floorDiv(other: UInt64): UInt64 = unwrap().floorDiv(other.unwrap()).wrap()
    override fun mod(other: UInt64): UInt64 = unwrap().mod(other.unwrap()).wrap()

    override fun and(other: UInt64): UInt64 = (unwrap() and other.unwrap()).wrap()
    override fun or(other: UInt64): UInt64 = (unwrap() or other.unwrap()).wrap()
    override fun xor(other: UInt64): UInt64 = (unwrap() xor other.unwrap()).wrap()
    override fun inv(): UInt64 = unwrap().inv().wrap()

    override fun shl(bitCount: Int): UInt64 = unwrap().shl(bitCount).wrap()
    override fun shr(bitCount: Int): UInt64 = unwrap().shr(bitCount).wrap()

    override fun countLeadingZeroBits(): Int = unwrap().countLeadingZeroBits()
    override fun countTrailingZeroBits(): Int = unwrap().countTrailingZeroBits()
    override fun countOneBits(): Int = unwrap().countOneBits()
    override fun takeHighestOneBit(): UInt64 = unwrap().takeHighestOneBit().wrap()
    override fun takeLowestOneBit(): UInt64 = unwrap().takeLowestOneBit().wrap()

    override fun toUInt8(): UInt8 = unwrap().toUByte().wrap()
    override fun toUInt16(): UInt16 = unwrap().toUShort().wrap()
    override fun toUInt32(): UInt32 = unwrap().toUInt().wrap()
    override fun toUInt64(): UInt64 = this
    override fun toUInt128(): UInt128 = unwrap().toUInt128()

    override fun toByte(): Byte = unwrap().toByte()
    override fun toUByte(): UByte = unwrap().toUByte()
    override fun toShort(): Short = unwrap().toShort()
    override fun toUShort(): UShort = unwrap().toUShort()
    override fun toInt(): Int = unwrap().toInt()
    override fun toUInt(): UInt = unwrap().toUInt()
    override fun toLong(): Long = unwrap().toLong()
    override fun toULong(): ULong = unwrap()

    override fun toHexString(hexFormat: HexFormat): String = unwrap().toHexString(hexFormat)
    override fun toString(radix: Int): String = unwrap().toString(radix)
    override fun toString(): String = defaultToString()

    override fun compareTo(other: UInt64): Int = unwrap().compareTo(other.unwrap())

    override fun unwrap(): ULong = rawValue

    companion object : UnsignedInt.Companion<UInt64>, Wrapper.Companion<UInt64, ULong> {
        override val SIZE_BYTES = ULong.SIZE_BYTES
        override val SIZE_BITS = ULong.SIZE_BITS
        override val MIN_VALUE = ULong.MIN_VALUE.wrap()
        override val MAX_VALUE = ULong.MAX_VALUE.wrap()
        override val ZERO = 0UL.wrap()
        override val ONE = 1UL.wrap()

        override fun ULong.wrap() = UInt64(rawValue = this)

        override fun fromValue(value: Any): UInt64 = when (value) {
            is Int -> value.toULong().wrap()
            is UnsignedIntConversions -> value.toUInt64()
            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
        }

        override fun fromString(string: String, radix: Int): UInt64 = string.toULong(radix = radix).wrap()
        override fun tryFromString(string: String, radix: Int): UInt64? = string.toULongOrNull(radix = radix)?.wrap()
    }
}