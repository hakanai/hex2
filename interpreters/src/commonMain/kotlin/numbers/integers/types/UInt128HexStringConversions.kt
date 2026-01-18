package garden.ephemeral.hex.interpreters.numbers.integers.types


internal fun uint128ToHex(value: UInt128, format: HexFormat): String {
    val piecewiseHexFormat = HexFormat {
        upperCase = format.upperCase
    }

    val temp = value.high.toHexString(piecewiseHexFormat) + value.low.toHexString(piecewiseHexFormat)

    // Maybe the result we have so far satisfies the format?
    if (!format.number.removeLeadingZeros &&
        format.number.minLength <= temp.length &&
        format.number.prefix.isEmpty() &&
        format.number.suffix.isEmpty()) {
        return temp
    }

    val buffer = StringBuilder(temp)

    if (format.number.removeLeadingZeros) {
        var start = 0
        while ((buffer.length - start) > format.number.minLength && buffer[start] == '0') {
            start++
        }
        buffer.deleteRange(0, start)
    }

    if (format.number.minLength > buffer.length) {
        buffer.insert(0, "0".repeat(format.number.minLength - buffer.length))
    }

    buffer.insert(0, format.number.prefix)
    buffer.append(format.number.suffix)

    return buffer.toString()
}

private fun hexToUInt128Impl(input: String, hexFormat: HexFormat): UInt128 {
    var temp = input
    val numberFormat = hexFormat.number

    require(temp.startsWith(prefix = numberFormat.prefix, ignoreCase = true)) {
        "Expected prefix \"${numberFormat.prefix}\", but input was: \"$temp\""
    }

    require(temp.endsWith(suffix = numberFormat.suffix, ignoreCase = true)) {
        "Expected suffix \"${numberFormat.suffix}\", but input was: \"$temp\""
    }

    temp = temp.substring(numberFormat.prefix.length, temp.length - numberFormat.suffix.length)

    // Maybe it will fit in a ULong?
    if (input.length <= 16) {
        return input.hexToULong(hexFormat).toUInt128()
    }

    val piecewiseHexFormat = HexFormat {
        upperCase = hexFormat.upperCase
    }

    val highStr = temp.substring(0, temp.length - 16)
    val lowStr = temp.substring(temp.length - 16, temp.length)

    val high = highStr.hexToULong(piecewiseHexFormat)
    val low = lowStr.hexToULong(piecewiseHexFormat)

    return UInt128(high, low)
}

/**
 * Parses a `UInt128` from this string using the specified format.
 *
 * The string must conform to the structure defined by the format.
 * Note that only the [HexFormat.number] property of the format  affects
 * the parsing of a numeric value.
 *
 * The input string must start with the prefix and end with the suffix
 * defined in the [HexFormat.number] property.
 *
 * It must also contain at least one hexadecimal digit between them.
 * If the number of hexadecimal digits exceeds 32, the excess leading digits
 * must be zeros. This ensures that the value represented by the hexadecimal
 * digits fits into a 128-bit `UInt128`.
 *
 * Parsing is performed in a case-insensitive manner, including for the
 * hexadecimal digits, prefix, and suffix.
 *
 * Refer to [HexFormat.NumberHexFormat] for details about the available
 * format options and their impact on parsing.
 *
 * @param format the [HexFormat] to use for parsing. Defaults to [HexFormat.Default].
 * @return the `UInt128` value parsed from this string.
 * @throws IllegalArgumentException if this string does not conform to the
 *   specified format, or if the hexadecimal digits represent a value that
 *   does not fit into a `UInt128`.
 */
fun String.hexToUInt128(format: HexFormat = HexFormat.Default): UInt128 =
    hexToUInt128Impl(this, format)
