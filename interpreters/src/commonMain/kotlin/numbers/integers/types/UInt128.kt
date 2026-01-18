package garden.ephemeral.hex.interpreters.numbers.integers.types

/**
 * A not really primitive type for an unsigned 128-bit integer.
 *
 * Would be a good candidate for a value class, as soon as multi-field value classes
 * become available.
 */
class UInt128 internal constructor(
    internal val high: ULong,
    internal val low: ULong,
) : Comparable<UInt128> {

    // Ranges
    // omitted for now

    //region Addition and subtraction

    operator fun plus(other: UByte): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: UShort): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: UInt): UInt128 = this.plus(other.toUInt128())
    operator fun plus(other: ULong): UInt128 = this.plus(other.toUInt128())

    operator fun plus(other: UInt128): UInt128 {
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

    operator fun minus(other: UInt128): UInt128 {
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

    operator fun times(other: UInt128): UInt128 {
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

    operator fun div(other: UInt128): UInt128 {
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

    operator fun rem(other: UInt128): UInt128 {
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

    fun floorDiv(other: UInt128): UInt128 = div(other)

    fun mod(other: UByte): UInt128 = this.mod(other.toUInt128())
    fun mod(other: UShort): UInt128 = this.mod(other.toUInt128())
    fun mod(other: UInt): UInt128 = this.mod(other.toUInt128())
    fun mod(other: ULong): UInt128 = this.mod(other.toUInt128())

    fun mod(other: UInt128): UInt128 = rem(other)

    //endregion

    //region Bitwise operations

    /**
     * Shifts this value left by the [bitCount] number of bits.
     *
     * Note that only the seven lowest-order bits of the [bitCount] are used as the shift distance.
     * The shift distance actually used is therefore always in the range `0..127`.
     */
    infix fun shl(bitCount: Int): UInt128 = when (val bitCount = bitCount and 0x7F) {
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
    infix fun shr(bitCount: Int): UInt128 = when (val bitCount = bitCount and 0x7F) {
        0 -> this
        in 0..63 -> UInt128(high = high shr bitCount, low = (low shr bitCount) or (high shl (64 - bitCount)))
        in 64..127 -> UInt128(high = 0UL, low = high shr (bitCount - 64))
        else -> throw AssertionError("Unreachable code reached: $bitCount")
    }

    /**
     * Performs a bitwise AND operation between the two values.
     */
    infix fun and(other: UInt128): UInt128 = UInt128(high = high and other.high, low = low and other.low)

    /**
     * Performs a bitwise OR operation between the two values.
     */
    infix fun or(other: UInt128): UInt128 = UInt128(high = high or other.high, low = low or other.low)

    /**
     * Performs a bitwise XOR operation between the two values.
     */
    infix fun xor(other: UInt128): UInt128 = UInt128(high = high xor other.high, low = low xor other.low)

    /**
     * Inverts the bits in this value.
     */
    fun inv(): UInt128 = UInt128(high = high.inv(), low = low.inv())

    //endregion

    //region Integer conversions

    /**
     * Converts this [UInt128] value to [Byte].
     *
     * If this value is less than or equal to [Byte.MAX_VALUE], the resulting `Byte` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `Byte` value is represented by the least significant 8 bits of this `UInt128` value.
     * Note that the resulting `Byte` value may be negative.
     */
    fun toByte(): Byte = low.toByte()

    /**
     * Converts this [UInt128] value to [Short].
     *
     * If this value is less than or equal to [Short.MAX_VALUE], the resulting `Short` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `Short` value is represented by the least significant 16 bits of this `UInt128` value.
     * Note that the resulting `Short` value may be negative.
     */
    fun toShort(): Short = low.toShort()

    /**
     * Converts this [UInt128] value to [Int].
     *
     * If this value is less than or equal to [Int.MAX_VALUE], the resulting `Int` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `Int` value is represented by the least significant 32 bits of this `UInt128` value.
     * Note that the resulting `Int` value may be negative.
     */
    fun toInt(): Int = low.toInt()

    /**
     * Converts this [UInt128] value to [Long].
     *
     * If this value is less than or equal to [Long.MAX_VALUE], the resulting `Long` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `Long` value is represented by the least significant 64 bits of this ``UInt128` value.
     * Note that the resulting `Long` value may be negative.
     */
    fun toLong(): Long = low.toLong()

    /**
     * Converts this [UInt128] value to [UByte].
     *
     * If this value is less than or equal to [UByte.MAX_VALUE], the resulting `UByte` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `UByte` value is represented by the least significant 8 bits of this `UInt128` value.
     */
    fun toUByte(): UByte = low.toUByte()

    /**
     * Converts this [UInt128] value to [UShort].
     *
     * If this value is less than or equal to [UShort.MAX_VALUE], the resulting `UShort` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `UShort` value is represented by the least significant 16 bits of this `UInt128` value.
     */
    fun toUShort(): UShort = low.toUShort()

    /**
     * Converts this [UInt128] value to [UInt].
     *
     * If this value is less than or equal to [UInt.MAX_VALUE], the resulting `UInt` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `UInt` value is represented by the least significant 32 bits of this `UInt128` value.
     */
    fun toUInt(): UInt = low.toUInt()

    /**
     * Converts this [UInt128] value to [ULong].
     *
     * If this value is less than or equal to [ULong.MAX_VALUE], the resulting `ULong` value represents
     * the same numerical value as this `UInt128`.
     *
     * The resulting `ULong` value is represented by the least significant 64 bits of this `UInt128` value.
     */
    fun toULong(): ULong = low

    // endregion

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
    fun toString(radix: Int): String = uint128ToString(this, radix)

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

    companion object {
        /**
         * Constant for 0.
         */
        val ZERO = UInt128(high = 0UL, low = 0UL)

        /**
         * Constant for 1.
         */
        val ONE = UInt128(high = 0UL, low = 1UL)

        /**
         * Constant for the minimum value a UInt128 can have.
         */
        val MIN_VALUE = ZERO

        /**
         * Constant for the maximum value a UInt128 can have.
         */
        val MAX_VALUE = UInt128(high = ULong.MAX_VALUE, low = ULong.MAX_VALUE)

        /**
         * The number of bytes used to represent a UInt128 in binary form.
         */
        const val SIZE_BYTES = 16

        /**
         * The number of bits used to represent a UInt128 in binary form.
         */
        const val SIZE_BITS = 128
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
