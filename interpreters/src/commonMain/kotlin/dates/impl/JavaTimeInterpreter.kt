package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.BigEndian
import kotlinx.datetime.DateTimeUnit

/**
 * Interpreter for Java time values.
 */
internal object JavaTimeInterpreter : AbstractFixedLengthInterpreter<InstantValue>(
    name = "java_time",
    valueType = InstantValue::class,
    valueLength = 8
) {
    override fun interpret(binary: Binary, position: Long): InstantValue {
        // Value is the number of milliseconds since January 1, 1970 (UTC)
        val value = BigEndian.getLong(binary, position)

        return InstantValue(
            length = 8,
            epoch = Epoch.UNIX,
            offset = UnnormalizedDuration(
                value = value,
                units = DateTimeUnit.MILLISECOND,
            ),
        )
    }
}