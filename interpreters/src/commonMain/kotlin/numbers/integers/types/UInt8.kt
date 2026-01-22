package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.binary.util.Wrapper
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Wrapper for [UByte] implementing [UnsignedInt].
 */
@JvmInline
value class UInt8 private constructor(private val rawValue: UByte) :
    UnsignedInt<UInt8>, UnsignedIntConversions, Wrapper<UInt8, UByte> {

    override fun plus(other: UInt8): UInt8 = (unwrap() + other.unwrap()).toUByte().wrap()
    override fun minus(other: UInt8): UInt8 = (unwrap() - other.unwrap()).toUByte().wrap()
    override fun times(other: UInt8): UInt8 = (unwrap() * other.unwrap()).toUByte().wrap()
    override fun div(other: UInt8): UInt8 = (unwrap() / other.unwrap()).toUByte().wrap()
    override fun rem(other: UInt8): UInt8 = (unwrap() % other.unwrap()).toUByte().wrap()
    override fun floorDiv(other: UInt8): UInt8 = unwrap().floorDiv(other.unwrap()).toUByte().wrap()
    override fun mod(other: UInt8): UInt8 = unwrap().mod(other.unwrap()).wrap()

    override fun and(other: UInt8): UInt8 = (unwrap() and other.unwrap()).wrap()
    override fun or(other: UInt8): UInt8 = (unwrap() or other.unwrap()).wrap()
    override fun xor(other: UInt8): UInt8 = (unwrap() xor other.unwrap()).wrap()
    override fun inv(): UInt8 = unwrap().inv().wrap()

    override fun shl(bitCount: Int): UInt8 = unwrap().toUInt().shl(bitCount).toUByte().wrap()
    override fun shr(bitCount: Int): UInt8 = unwrap().toUInt().shr(bitCount).toUByte().wrap()

    override fun countLeadingZeroBits(): Int = unwrap().countLeadingZeroBits()
    override fun countTrailingZeroBits(): Int = unwrap().countTrailingZeroBits()
    override fun countOneBits(): Int = unwrap().countOneBits()
    override fun takeHighestOneBit(): UInt8 = unwrap().takeHighestOneBit().wrap()
    override fun takeLowestOneBit(): UInt8 = unwrap().takeLowestOneBit().wrap()

    override fun toUInt8(): UInt8 = this
    override fun toUInt16(): UInt16 = unwrap().toUShort().wrap()
    override fun toUInt32(): UInt32 = unwrap().toUInt().wrap()
    override fun toUInt64(): UInt64 = unwrap().toULong().wrap()
    override fun toUInt128(): UInt128 = unwrap().toUInt128()

    override fun toByte(): Byte = unwrap().toByte()
    override fun toUByte(): UByte = unwrap()
    override fun toShort(): Short = unwrap().toShort()
    override fun toUShort(): UShort = unwrap().toUShort()
    override fun toInt(): Int = unwrap().toInt()
    override fun toUInt(): UInt = unwrap().toUInt()
    override fun toLong(): Long = unwrap().toLong()
    override fun toULong(): ULong = unwrap().toULong()

    override fun toHexString(hexFormat: HexFormat): String = unwrap().toHexString(hexFormat)
    override fun toString(radix: Int): String = unwrap().toString(radix)
    override fun toString(): String = toString(radix = 10)

    override fun compareTo(other: UInt8): Int = unwrap().compareTo(other.unwrap())

    override fun unwrap(): UByte = rawValue

    companion object : UnsignedInt.Companion<UInt8>, Wrapper.Companion<UInt8, UByte> {
        override val SIZE_BYTES: Int get() = UByte.SIZE_BYTES
        override val SIZE_BITS: Int get() = UByte.SIZE_BITS
        override val MIN_VALUE = UByte.MIN_VALUE.wrap()
        override val MAX_VALUE = UByte.MAX_VALUE.wrap()
        override val ZERO: UInt8 get() = 0U.toUByte().wrap()
        override val ONE: UInt8 get() = 1U.toUByte().wrap()
        override fun fromValue(value: Any): UInt8 = when (value) {
            is Int -> value.toUByte().wrap()
            is UnsignedIntConversions -> value.toUInt8()
            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
        }

        override fun fromString(string: String, radix: Int): UInt8 = string.toUByte(radix = radix).wrap()
        override fun tryFromString(string: String, radix: Int): UInt8? = string.toUByteOrNull(radix = radix)?.wrap()

        override fun UByte.wrap() = UInt8(rawValue = this)
    }
}