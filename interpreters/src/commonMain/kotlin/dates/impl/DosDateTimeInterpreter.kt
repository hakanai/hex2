package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.LocalDateTimeValue

/**
 * Interprets a pair of DOS date and time.
 */
internal object DosDateTimeInterpreter : AbstractFixedLengthInterpreter<LocalDateTimeValue>(
    name = "dos_date_time",
    valueType = LocalDateTimeValue::class,
    valueLength = 4
) {
    public override fun interpret(binary: Binary, position: Long): LocalDateTimeValue {
        val date = DosDateInterpreter.interpret(binary, position + 2, 2)
        val time = DosTimeInterpreter.interpret(binary, position, 2)
        return LocalDateTimeValue(date, time)
    }
}
