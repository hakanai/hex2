package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.LittleEndian
import kotlinx.datetime.DateTimeUnit

/**
 * Interpreter for Windows NT `FILETIME` values, which are used in a number of other formats.
 */
internal object WindowsFileTimeInterpreter : AbstractFixedLengthInterpreter<InstantValue>(
    name = "win_file_time",
    valueType = InstantValue::class,
    valueLength = 8,
) {
    private val FileTimeOffsetUnits = DateTimeUnit.NANOSECOND * 100

    private const val NANOS_PER_TIME_UNIT = 100
    private const val TIME_UNITS_PER_MILLISECOND = 10000

    override fun interpret(binary: Binary, position: Long): InstantValue {
        // Value is the number of 100-nanosecond intervals since January 1, 1601 (UTC)
        val value = LittleEndian.getLong(binary, position)

        val offset = UnnormalizedDuration(value = value, units = FileTimeOffsetUnits)

        return InstantValue(
            length = 8,
            epoch = Epoch.WindowsFileTime,
            offset = offset,
        )
    }
}
