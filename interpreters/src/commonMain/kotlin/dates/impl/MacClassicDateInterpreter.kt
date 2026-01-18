package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.BigEndian
import kotlinx.datetime.DateTimeUnit

/**
 * Interpreter for classic macOS (up to v9) date values.
 */
internal object MacClassicDateInterpreter : AbstractFixedLengthInterpreter<InstantValue>(
    name = "mac_classic_date",
    valueType = InstantValue::class,
    valueLength = 4
) {
    override fun interpret(binary: Binary, position: Long): InstantValue {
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
}
