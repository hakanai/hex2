package garden.ephemeral.hex.interpreters.numbers.integers.types

/**
 * Conversions to primitive types common across multiple types.
 */
interface PrimitiveConversions {

    /**
     * Converts this value to `Byte`.
     *
     * Behaves the same as [toUByte], except that the value is then converted
     * to a signed `Byte`. So, if the value gets truncated, it can become negative.
     */
    fun toByte(): Byte

    /**
     * Converts this value to [UByte].
     *
     * If this value is narrower than a `UByte`:
     *   - The resulting `UByte` value represents the same numerical value as this value.
     *   - The least significant bits of the resulting `UByte` value are the same as
     *     the bits of this value, whereas the most significant bits are filled with zeroes.
     *
     * If this value is wider than a `UByte`:
     *   - The resulting `UByte` value represents the same numerical value as this
     *     value, only if this value is less than or equal to [UByte.MAX_VALUE].
     *   - The resulting `UByte` value is represented by the least significant
     *     8 bits of this value.
     *
     * If this value is a `UByte`, this value is returned as-is.
     */
    fun toUByte(): UByte

    /**
     * Converts this value to `Short`.
     *
     * Behaves the same as [toUShort], except that the value is then converted
     * to a signed `Short`. So, if the value gets truncated, it can become negative.
     */
    fun toShort(): Short

    /**
     * Converts this value to [UShort].
     *
     * If this value is narrower than a `UShort`:
     *   - The resulting `UShort` value represents the same numerical value as this value.
     *   - The least significant bits of the resulting `UShort` value are the same as
     *     the bits of this value, whereas the most significant bits are filled with zeroes.
     *
     * If this value is wider than a `UShort`:
     *   - The resulting `UShort` value represents the same numerical value as this
     *     value, only if this value is less than or equal to [UShort.MAX_VALUE].
     *   - The resulting `UShort` value is represented by the least significant
     *     16 bits of this value.
     *
     * If this value is a `UShort`, this value is returned as-is.
     */
    fun toUShort(): UShort

    /**
     * Converts this value to `Int`.
     *
     * Behaves the same as [toUInt], except that the value is then converted
     * to a signed `Int`. So, if the value gets truncated, it can become negative.
     */
    fun toInt(): Int

    /**
     * Converts this value to [UInt].
     *
     * If this value is narrower than a `UInt`:
     *   - The resulting `UInt` value represents the same numerical value as this value.
     *   - The least significant bits of the resulting `UInt` value are the same as
     *     the bits of this value, whereas the most significant bits are filled with zeroes.
     *
     * If this value is wider than a `UInt`:
     *   - The resulting `UInt` value represents the same numerical value as this
     *     value, only if this value is less than or equal to [UInt.MAX_VALUE].
     *   - The resulting `UInt` value is represented by the least significant
     *     32 bits of this value.
     *
     * If this value is a `UInt`, this value is returned as-is.
     */
    fun toUInt(): UInt

    /**
     * Converts this value to `Long`.
     *
     * Behaves the same as [toULong], except that the value is then converted
     * to a signed `Long`. So, if the value gets truncated, it can become negative.
     */
    fun toLong(): Long

    /**
     * Converts this value to [ULong].
     *
     * If this value is narrower than a `ULong`:
     *   - The resulting `ULong` value represents the same numerical value as this value.
     *   - The least significant bits of the resulting `ULong` value are the same as
     *     the bits of this value, whereas the most significant bits are filled with zeroes.
     *
     * If this value is wider than a `ULong`:
     *   - The resulting `ULong` value represents the same numerical value as this
     *     value, only if this value is less than or equal to [ULong.MAX_VALUE].
     *   - The resulting `ULong` value is represented by the least significant
     *     64 bits of this value.
     *
     * If this value is a `ULong`, this value is returned as-is.
     */
    fun toULong(): ULong

}
