package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.LocalTimeValue
import garden.ephemeral.hex.interpreters.util.LittleEndian
import garden.ephemeral.hex.interpreters.util.UnsignedOperations

/**
 * Interpreter for MS-DOS time values, which are used in a number of other formats.
 */
internal object DosTimeInterpreter : AbstractFixedLengthInterpreter<LocalTimeValue>(
    name = "dos_time",
    valueType = LocalTimeValue::class,
    valueLength = 2,
) {
    private val SecondField = UnsignedOperations.OfUShort.lowest(numBits = 5)
    private val MinuteField = SecondField.next(numBits = 6)
    private val HourField = MinuteField.next(numBits = 5)
    private const val SECOND_RESOLUTION = 2

    public override fun interpret(binary: Binary, position: Long): LocalTimeValue {
        val value: UShort = LittleEndian.getUShort(binary, position)
        return LocalTimeValue(
            length = 2,
            hour = HourField.evaluate(value).toInt(),
            minute = MinuteField.evaluate(value).toInt(),
            second = SecondField.evaluate(value).toInt() * SECOND_RESOLUTION,
            nanosecond = 0,
        )
    }
}
