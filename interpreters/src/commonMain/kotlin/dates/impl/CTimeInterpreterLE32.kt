package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.LittleEndian
import kotlinx.datetime.DateTimeUnit

/**
 * Interpreter for 32-bit Little Endian C `time_t` values.
 */
internal object CTimeInterpreterLE32 : AbstractFixedLengthInterpreter<InstantValue>(
    name = "c_time32_le",
    valueType = InstantValue::class,
    valueLength = 4
) {
    override fun interpret(binary: Binary, position: Long): InstantValue {
        // Value is the number of seconds intervals since January 1, 1970 (UTC)
        val offset = LittleEndian.getInt(binary, position).toLong()

        return InstantValue(
            length = valueLength,
            epoch = Epoch.UNIX,
            offset = UnnormalizedDuration(value = offset, units = DateTimeUnit.SECOND),
        )
    }
}
