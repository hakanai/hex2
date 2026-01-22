package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.binary.util.Wrapper
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8.Companion.wrap
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * Wrapper for [UInt] implementing [UnsignedInt].
 */
@JvmInline
value class UInt32 private constructor(private val rawValue: UInt) :
    UnsignedInt<UInt32>, UnsignedIntConversions, Wrapper<UInt32, UInt> {

    override fun plus(other: UInt32): UInt32 = (unwrap() + other.unwrap()).wrap()
    override fun minus(other: UInt32): UInt32 = (unwrap() - other.unwrap()).wrap()
    override fun times(other: UInt32): UInt32 = (unwrap() * other.unwrap()).wrap()
    override fun div(other: UInt32): UInt32 = (unwrap() / other.unwrap()).wrap()
    override fun rem(other: UInt32): UInt32 = (unwrap() % other.unwrap()).wrap()
    override fun floorDiv(other: UInt32): UInt32 = unwrap().floorDiv(other.unwrap()).wrap()
    override fun mod(other: UInt32): UInt32 = unwrap().mod(other.unwrap()).wrap()

    override fun and(other: UInt32): UInt32 = (unwrap() and other.unwrap()).wrap()
    override fun or(other: UInt32): UInt32 = (unwrap() or other.unwrap()).wrap()
    override fun xor(other: UInt32): UInt32 = (unwrap() xor other.unwrap()).wrap()
    override fun inv(): UInt32 = unwrap().inv().wrap()

    override fun shl(bitCount: Int): UInt32 = unwrap().shl(bitCount).wrap()
    override fun shr(bitCount: Int): UInt32 = unwrap().shr(bitCount).wrap()

    override fun countLeadingZeroBits(): Int = unwrap().countLeadingZeroBits()
    override fun countTrailingZeroBits(): Int = unwrap().countTrailingZeroBits()
    override fun countOneBits(): Int = unwrap().countOneBits()
    override fun takeHighestOneBit(): UInt32 = unwrap().takeHighestOneBit().wrap()
    override fun takeLowestOneBit(): UInt32 = unwrap().takeLowestOneBit().wrap()

    override fun toUInt8(): UInt8 = unwrap().toUByte().wrap()
    override fun toUInt16(): UInt16 = unwrap().toUShort().wrap()
    override fun toUInt32(): UInt32 = this
    override fun toUInt64(): UInt64 = unwrap().toULong().wrap()
    override fun toUInt128(): UInt128 = unwrap().toUInt128()

    override fun toByte(): Byte = unwrap().toByte()
    override fun toUByte(): UByte = unwrap().toUByte()
    override fun toShort(): Short = unwrap().toShort()
    override fun toUShort(): UShort = unwrap().toUShort()
    override fun toInt(): Int = unwrap().toInt()
    override fun toUInt(): UInt = unwrap()
    override fun toLong(): Long = unwrap().toLong()
    override fun toULong(): ULong = unwrap().toULong()

    override fun toHexString(hexFormat: HexFormat): String = unwrap().toHexString(hexFormat)
    override fun toString(): String = defaultToString()
    override fun toString(radix: Int): String = unwrap().toString(radix)

    override fun compareTo(other: UInt32): Int = unwrap().compareTo(other.unwrap())

    override fun unwrap(): UInt = rawValue

    companion object : UnsignedInt.Companion<UInt32>, Wrapper.Companion<UInt32, UInt> {
        override val SIZE_BYTES: Int get() = UInt.SIZE_BYTES
        override val SIZE_BITS: Int get() = UInt.SIZE_BITS
        override val MIN_VALUE = UInt.MIN_VALUE.wrap()
        override val MAX_VALUE = UInt.MAX_VALUE.wrap()
        override val ZERO: UInt32 get() = 0U.wrap()
        override val ONE: UInt32 get() = 1U.wrap()

        override fun fromValue(value: Any): UInt32 = when (value) {
            is Int -> value.toUInt().wrap()
            is UnsignedIntConversions -> value.toUInt32()
            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
        }

        override fun fromString(string: String, radix: Int): UInt32 = string.toUInt(radix = radix).wrap()
        override fun tryFromString(string: String, radix: Int): UInt32? = string.toUIntOrNull(radix = radix)?.wrap()

        override fun UInt.wrap() = UInt32(rawValue = this)
    }
}