package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.BigEndian
import kotlinx.datetime.DateTimeUnit

/**
 * Interprets a Java time value.
 */
internal fun interpretJavaTime(binary: Binary, position: Long): InstantValue {
    // Value is the number of milliseconds since January 1, 1970 (UTC)
    val value = BigEndian.getSInt64(binary, position)

    return InstantValue(
        length = 8,
        epoch = Epoch.UNIX,
        offset = UnnormalizedDuration(
            value = value,
            units = DateTimeUnit.MILLISECOND,
        ),
    )
}
