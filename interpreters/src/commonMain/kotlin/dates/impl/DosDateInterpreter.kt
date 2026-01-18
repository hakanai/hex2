package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.LocalDateValue
import garden.ephemeral.hex.interpreters.util.LittleEndian.getUShort
import garden.ephemeral.hex.interpreters.util.UnsignedOperations

/**
 * Interpreter for MS-DOS date values, which are used in a number of other formats.
 */
internal object DosDateInterpreter : AbstractFixedLengthInterpreter<LocalDateValue>(
    name = "dos_date",
    valueType = LocalDateValue::class,
    valueLength = 2
) {
    private val DayField = UnsignedOperations.OfUShort.lowest(numBits = 5)
    private val MonthField = DayField.next(numBits = 4)
    private val YearField = MonthField.next(numBits = 7)
    private const val YEAR_OFFSET = 1980

    public override fun interpret(binary: Binary, position: Long): LocalDateValue {
        val value: UShort = getUShort(binary, position)
        return LocalDateValue(
            length = 2,
            year = YearField.evaluate(value).toInt() + YEAR_OFFSET,
            month = MonthField.evaluate(value).toInt(),
            day = DayField.evaluate(value).toInt(),
        )
    }
}
