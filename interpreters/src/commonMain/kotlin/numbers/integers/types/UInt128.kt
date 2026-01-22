package garden.ephemeral.hex.interpreters.numbers.integers.types

import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt16.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt32.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt64.Companion.wrap
import garden.ephemeral.hex.interpreters.numbers.integers.types.UInt8.Companion.wrap
import garden.ephemeral.hex.interpreters.util.UnsignedInt

/**
 * A not really primitive type for an unsigned 128-bit integer.
 *
 * Would be a good candidate for a value class, as soon as multi-field value classes
 * become available.
 */
class UInt128 internal constructor(
    internal val high: ULong,
    internal val low: ULong,
) : UnsignedInt<UInt128>, UnsignedIntConversions {

    // Ranges
    // omitted for now

    //region Addition and subtraction

    operator fun plus(other: UByte): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: UShort): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: UInt): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: ULong): UInt128 = this.plus(other.toUInt128())

    override operator fun plus(other: UInt128): UInt128 {
        val lowSum = low + other.low
        val carry = if (lowSum < low) 1u else 0u
        return UInt128(high = high + other.high + carry, low = lowSum)
    }

    operator fun inc(): UInt128 {
        val lowInc = low + 1u
        val carry = if (lowInc == 0uL) 1u else 0u
        return UInt128(high = high + carry, low = lowInc)
    }

    operator fun minus(other: UByte): UInt128 = this.minus(other.toUInt128())
    operator fun minus(other: UShort): UInt128 = this.minus(other.toUInt128())
    operator fun minus(other: UInt): UInt128 = this.minus(other.toUInt128())
    operator fun minus(other: ULong): UInt128 = this.minus(other.toUInt128())

    override operator fun minus(other: UInt128): UInt128 {
        val lowDifference = low - other.low
        val borrow = if (low < other.low) 1u else 0u
        return UInt128(high = high - other.high - borrow, low = lowDifference)
    }

    operator fun dec(): UInt128 {
        val lowDec = low - 1u
        val borrow = if (low == 0uL) 1u else 0u
        return UInt128(high = high - borrow, low = lowDec)
    }

    //endregion

    //region Multiplication and division

    operator fun times(other: UByte): UInt128 = this.times(other.toUInt128())
    operator fun times(other: UShort): UInt128 = this.times(other.toUInt128())
    operator fun times(other: UInt): UInt128 = this.times(other.toUInt128())
    operator fun times(other: ULong): UInt128 = this.times(other.toUInt128())

    override operator fun times(other: UInt128): UInt128 {
        return twoLimbMultiply(this, other)
    }

    fun divRem(other: UInt128): Pair<UInt128, UInt128> {
        if (other.high == 0UL) {
            if (other.low == 0UL) {
                throw ArithmeticException("Division by zero")
            }

            if (high == 0UL) {
                // both fit in 64 bits
                return Pair((low / other.low).toUInt128(), (low % other.low).toUInt128())
            }
        }

        return when {
            other == this -> Pair(ONE, ZERO)
            other > this -> Pair(ZERO, this)
            else -> longDivide(dividend = this, divisor = other)
        }
    }

    operator fun div(other: UByte): UInt128 = this.div(other.toUInt128())
    operator fun div(other: UShort): UInt128 = this.div(other.toUInt128())
    operator fun div(other: UInt): UInt128 = this.div(other.toUInt128())
    operator fun div(other: ULong): UInt128 = this.div(other.toUInt128())

    override operator fun div(other: UInt128): UInt128 {
        if (other.high == 0UL) {
            if (other.low == 0UL) {
                throw ArithmeticException("Division by zero")
            }

            if (high == 0UL) {
                // both fit in 64 bits
                return (low / other.low).toUInt128()
            }
        }

        return when {
            other == this -> ONE
            other > this -> ZERO
            else -> longDivide(dividend = this, divisor = other).first
        }
    }

    operator fun rem(other: UByte): UInt128 = this.rem(other.toUInt128())
    operator fun rem(other: UShort): UInt128 = this.rem(other.toUInt128())
    operator fun rem(other: UInt): UInt128 = this.rem(other.toUInt128())
    operator fun rem(other: ULong): UInt128 = this.rem(other.toUInt128())

    override operator fun rem(other: UInt128): UInt128 {
        if (other.high == 0UL) {
            if (other.low == 0UL) {
                throw ArithmeticException("Division by zero")
            }

            if (high == 0UL) {
                // both fit in 64 bits
                return (low % other.low).toUInt128()
            }
        }

        return when {
            other == this -> ZERO
            other > this -> this
            else -> longDivide(dividend = this, divisor = other).second
        }
    }

    // For whatever reason, `floorDiv` and `mod` are not infix functions.
    // Also, they are very redundant on an unsigned type, but the other unsigned types define them.

    fun floorDiv(other: UByte): UInt128 = this.floorDiv(other.toUInt128())
    fun floorDiv(other: UShort): UInt128 = this.floorDiv(other.toUInt128())
    fun floorDiv(other: UInt): UInt128 = this.floorDiv(other.toUInt128())
    fun floorDiv(other: ULong): UInt128 = this.floorDiv(other.toUInt128())

    override fun floorDiv(other: UInt128): UInt128 = div(other)

    fun mod(other: UByte): UInt128 = this.mod(other.toUInt128())
    fun mod(other: UShort): UInt128 = this.mod(other.toUInt128())
    fun mod(other: UInt): UInt128 = this.mod(other.toUInt128())
    fun mod(other: ULong): UInt128 = this.mod(other.toUInt128())

    override fun mod(other: UInt128): UInt128 = rem(other)

    //endregion

    //region Bitwise boolean operations

    /**
     * Performs a bitwise AND operation between the two values.
     */
    override infix fun and(other: UInt128): UInt128 = UInt128(high = high and other.high, low = low and other.low)

    override infix fun or(other: UInt128): UInt128 = UInt128(high = high or other.high, low = low or other.low)

    override infix fun xor(other: UInt128): UInt128 = UInt128(high = high xor other.high, low = low xor other.low)

    override fun inv(): UInt128 = UInt128(high = high.inv(), low = low.inv())

    //endregion

    //region Bit shift operations

    /**
     * Shifts this value left by the [bitCount] number of bits.
     *
     * Note that only the seven lowest-order bits of the [bitCount] are used as the shift distance.
     * The shift distance actually used is therefore always in the range `0..127`.
     */
    override infix fun shl(bitCount: Int): UInt128 = when (val bitCount = bitCount and 0x7F) {
        0 -> this
        in 0..63 -> UInt128(high = (high shl bitCount) or (low shr (64 - bitCount)), low = low shl bitCount)
        in 64..127 -> UInt128(high = low shl (bitCount - 64), low = 0UL)
        else -> throw AssertionError("Unreachable code reached: $bitCount")
    }

    /**
     * Shifts this value right by the [bitCount] number of bits, filling the leftmost bits with zeros.
     *
     * Note that only the seven lowest-order bits of the [bitCount] are used as the shift distance.
     * The shift distance actually used is therefore always in the range `0..127`.
     */
    override infix fun shr(bitCount: Int): UInt128 = when (val bitCount = bitCount and 0x7F) {
        0 -> this
        in 0..63 -> UInt128(high = high shr bitCount, low = (low shr bitCount) or (high shl (64 - bitCount)))
        in 64..127 -> UInt128(high = 0UL, low = high shr (bitCount - 64))
        else -> throw AssertionError("Unreachable code reached: $bitCount")
    }

    //endregion

    //region Bit counting operations

    /**
     * Counts the number of set bits in the binary representation of this
     * [UInt128] number.
     */
    override fun countOneBits(): Int = high.countOneBits() + low.countOneBits()

    /**
     * Counts the number of consecutive most significant bits that are zero in
     * the binary representation of this [UInt128] number.
     */
    override fun countLeadingZeroBits(): Int {
        val highCount = high.countLeadingZeroBits()
        return if (highCount < 64) {
            highCount
        } else {
            64 + low.countLeadingZeroBits()
        }
    }

    /**
     * Counts the number of consecutive least significant bits that are zero in
     * the binary representation of this [UInt128] number.
     */
    override fun countTrailingZeroBits(): Int {
        val lowCount = low.countTrailingZeroBits()
        return if (lowCount < 64) {
            lowCount
        } else {
            64 + high.countTrailingZeroBits()
        }
    }

    /**
     * Returns a number having a single bit set in the position of the highest set bit
     * of this [UInt128] number, or zero, if this number is zero.
     */
    override fun takeHighestOneBit(): UInt128 {
        val highResult = high.takeHighestOneBit()
        return if (highResult != 0UL) {
            UInt128(high = highResult, low = 0UL)
        } else {
            UInt128(high = 0UL, low = low.takeHighestOneBit())
        }
    }

    /**
     * Returns a number having a single bit set in the position of the lowest set bit
     * of this [UInt128] number, or zero, if this number is zero.
     */
    override fun takeLowestOneBit(): UInt128 {
        val lowResult = low.takeLowestOneBit()
        return if (lowResult != 0UL) {
            UInt128(high = 0UL, low = lowResult)
        } else {
            UInt128(high = high.takeLowestOneBit(), low = 0UL)
        }
    }

    // XXX: Also on UInt and friends, but not here yet:
    // fun UInt128.rotateLeft(bitCount: Int): UInt128 = ...
    // fun UInt128.rotateRight(bitCount: Int): UInt128 = ...

    // endregion

    //region Primitive conversions

    override fun toByte(): Byte = low.toByte()

    override fun toUByte(): UByte = low.toUByte()

    override fun toShort(): Short = low.toShort()

    override fun toUShort(): UShort = low.toUShort()

    override fun toInt(): Int = low.toInt()

    override fun toUInt(): UInt = low.toUInt()

    override fun toLong(): Long = low.toLong()

    override fun toULong(): ULong = low

    // endregion

    //region Unsigned int conversions

    override fun toUInt8(): UInt8 = toUByte().wrap()
    override fun toUInt16(): UInt16 = toUShort().wrap()
    override fun toUInt32(): UInt32 = toUInt().wrap()
    override fun toUInt64(): UInt64 = toULong().wrap()
    override fun toUInt128(): UInt128 = this

    //endregion

    // Floating point conversions
    // omitted for now

    //region String conversions

    /**
     * Formats this `UInt128` value using the specified format.
     *
     * Note that only the [HexFormat.upperCase] and [HexFormat.number] properties of the format instance
     * affect the formatting result of this numeric value.
     * The [HexFormat.upperCase] property determines whether upper-case (0-9, A-F) or lower-case (0-9, a-f)
     * hexadecimal digits are used for the conversion.
     * The [HexFormat.number] property adjusts the length of the hexadecimal representation by adding
     * or removing leading zeros as needed, and specifies the strings that prefix and suffix the resulting
     * representation.
     * Refer to [HexFormat.NumberHexFormat] for details about the available format options and their
     * impact on formatting.
     *
     * @param format the HexFormat to use for formatting. Defaults to [HexFormat.Default].
     * @return the result of formatting this value using the specified format.
     */
    fun toHexString(hexFormat: HexFormat = HexFormat.Default): String = uint128ToHex(this, hexFormat)

    /**
     * Converts to a string representation using the given radix.
     *
     * @param radix the radix.
     * @return the string.
     */
    override fun toString(radix: Int): String = uint128ToString(this, radix)

    override fun toString(): String = toString(radix = 10)

    //endregion

    //region Comparisons

    operator fun compareTo(other: UByte): Int = this.compareTo(other.toULong())

    operator fun compareTo(other: UShort): Int = this.compareTo(other.toULong())

    operator fun compareTo(other: UInt): Int = this.compareTo(other.toULong())

    operator fun compareTo(other: ULong): Int {
        if (high != 0UL) {
            return 1
        }
        return low.compareTo(other)
    }

    override fun compareTo(other: UInt128): Int {
        val comp = high.compareTo(other.high)
        if (comp != 0) {
            return comp
        }
        return low.compareTo(other.low)
    }

    override fun equals(other: Any?): Boolean {
        if (other === this) return true
        if (other !is UInt128) return false
        return high == other.high && low == other.low
    }

    override fun hashCode(): Int = high.hashCode() * 31 + low.hashCode()

    //endregion

    companion object : UnsignedInt.Companion<UInt128> {
        override val SIZE_BYTES = 16
        override val SIZE_BITS = 128
        override val MIN_VALUE = UInt128(high = ULong.MIN_VALUE, low = ULong.MIN_VALUE)
        override val MAX_VALUE = UInt128(high = ULong.MAX_VALUE, low = ULong.MAX_VALUE)
        override val ZERO = UInt128(high = 0UL, low = 0UL)
        override val ONE = UInt128(high = 0UL, low = 1UL)

        override fun fromValue(value: Any): UInt128 = when (value) {
            is Int -> value.toUInt128()
            is UnsignedIntConversions -> value.toUInt128()
            else -> throw UnsupportedOperationException("Unsupported input type: ${this::class}")
        }

        override fun fromString(string: String, radix: Int): UInt128 = string.toUInt128(radix = radix)
        override fun tryFromString(string: String, radix: Int): UInt128? = string.toUInt128OrNull(radix = radix)
    }
}

/**
 * Converts this [UByte] value to [UInt128].
 *
 * The resulting `UInt128` value represents the same numerical value as this `UByte`.
 *
 * The least significant 8 bits of the resulting `UInt128` value are the same as the bits of this `UByte` value,
 * whereas the most significant 120 bits are filled with zeros.
 */
fun UByte.toUInt128(): UInt128 = toULong().toUInt128()

/**
 * Converts this [UShort] value to [UInt128].
 *
 * The resulting `UInt128` value represents the same numerical value as this `UShort`.
 *
 * The least significant 16 bits of the resulting `UInt128` value are the same as the bits of this `UShort` value,
 * whereas the most significant 112 bits are filled with zeros.
 */
fun UShort.toUInt128(): UInt128 = toULong().toUInt128()

/**
 * Converts this [UInt] value to [UInt128].
 *
 * The resulting `UInt128` value represents the same numerical value as this `UInt`.
 *
 * The least significant 32 bits of the resulting `UInt128` value are the same as the bits of this `UInt` value,
 * whereas the most significant 96 bits are filled with zeros.
 */
fun UInt.toUInt128(): UInt128 = toULong().toUInt128()

/**
 * Converts this [ULong] value to [UInt128].
 *
 * The resulting `UInt128` value represents the same numerical value as this `ULong`.
 *
 * The least significant 64 bits of the resulting `UInt128` value are the same as the bits of this `ULong` value,
 * whereas the most significant 64 bits are filled with zeros.
 */
fun ULong.toUInt128(): UInt128 = UInt128(high = 0UL, low = this)

/**
 * Converts this [Byte] value to [UInt128].
 *
 * If this value is positive, the resulting `UInt128` value represents the same numerical value as this `Byte`.
 *
 * The least significant 8 bits of the resulting `UInt128` value are the same as the bits of this `Byte` value,
 * whereas the most significant 120 bits are filled with the sign bit of this value.
 */
fun Byte.toUInt128(): UInt128 = UInt128(high = if (this < 0) ULong.MAX_VALUE else 0UL, low = toULong())

/**
 * Converts this [Short] value to [UInt128].
 *
 * If this value is positive, the resulting `UInt128` value represents the same numerical value as this `Short`.
 *
 * The least significant 16 bits of the resulting `UInt128` value are the same as the bits of this `Short` value,
 * whereas the most significant 112 bits are filled with the sign bit of this value.
 */
fun Short.toUInt128(): UInt128 = UInt128(high = if (this < 0) ULong.MAX_VALUE else 0UL, low = toULong())

/**
 * Converts this [Int] value to [UInt128].
 *
 * If this value is positive, the resulting `UInt128` value represents the same numerical value as this `Int`.
 *
 * The least significant 32 bits of the resulting `UInt128` value are the same as the bits of this `Int` value,
 * whereas the most significant 96 bits are filled with the sign bit of this value.
 */
fun Int.toUInt128(): UInt128 = UInt128(high = if (this < 0) ULong.MAX_VALUE else 0UL, low = toULong())

/**
 * Converts this [Long] value to [UInt128].
 *
 * If this value is positive, the resulting `UInt128` value represents the same numerical value as this `Long`.
 *
 * The least significant 64 bits of the resulting `UInt128` value are the same as the bits of this `Long` value,
 * whereas the most significant 64 bits are filled with the sign bit of this value.
 */
fun Long.toUInt128(): UInt128 = UInt128(high = if (this < 0) ULong.MAX_VALUE else 0UL, low = toULong())
