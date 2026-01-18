package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.BigEndian
import kotlinx.datetime.DateTimeUnit

private const val NANOSECONDS_PER_SECOND: Long = 1_000_000_000L

/**
 * Interprets for NeXTSTEP/Mac OS X `NSDate` / `CFDateRef` values.
 */
internal fun interpretMacNSDateInstant(binary: Binary, position: Long): InstantValue {
    // Value is the number of seconds since January 1, 2001 (UTC)
    val value = Double.fromBits(BigEndian.getLong(binary, position))

    val integerPart = value.toLong()
    val fractionalPart = value - integerPart

    val dayOffset = UnnormalizedDuration(
        value = integerPart,
        units = DateTimeUnit.SECOND,
    )
    val nanosecondOffset = UnnormalizedDuration(
        value = (fractionalPart * NANOSECONDS_PER_SECOND).toLong(),
        units = DateTimeUnit.NANOSECOND,
    )

    return InstantValue(
        length = 8,
        epoch = Epoch.NSDate,
        offset = dayOffset + nanosecondOffset,
    )
}

/**
 * Interprets classic macOS (up to v9) date values.
 */
internal fun interpretMacClassicInstant(binary: Binary, position: Long): InstantValue {
    // The value is seconds since January 1, 1904 (UTC)
    val value: UInt = BigEndian.getUInt(binary, position)

    return InstantValue(
        length = 4,
        epoch = Epoch.MacClassic,
        offset = UnnormalizedDuration(
            value = value.toLong(),
            units = DateTimeUnit.MILLISECOND,
        ),
    )
}
