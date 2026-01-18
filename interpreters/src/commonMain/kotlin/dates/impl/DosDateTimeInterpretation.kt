package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.dates.LocalDateTimeValue
import garden.ephemeral.hex.interpreters.dates.LocalDateValue
import garden.ephemeral.hex.interpreters.dates.LocalTimeValue
import garden.ephemeral.hex.interpreters.util.LittleEndian
import garden.ephemeral.hex.interpreters.util.LittleEndian.getUShort
import garden.ephemeral.hex.interpreters.util.UnsignedOperations

private val DayField = UnsignedOperations.OnUShort.lowest(numBits = 5)
private val MonthField = DayField.next(numBits = 4)
private val YearField = MonthField.next(numBits = 7)
private const val YEAR_OFFSET = 1980

internal fun interpretDosDate(binary: Binary, position: Long): LocalDateValue {
    val value: UShort = getUShort(binary, position)
    return LocalDateValue(
        length = 2,
        year = YearField.evaluate(value).toInt() + YEAR_OFFSET,
        month = MonthField.evaluate(value).toInt(),
        day = DayField.evaluate(value).toInt(),
    )
}

private val SecondField = UnsignedOperations.OnUShort.lowest(numBits = 5)
private val MinuteField = SecondField.next(numBits = 6)
private val HourField = MinuteField.next(numBits = 5)
private const val SECOND_RESOLUTION = 2

/**
 * Interprets MS-DOS time values, which are used in a number of other formats.
 */
internal fun interpretDosTime(binary: Binary, position: Long): LocalTimeValue {
    val value: UShort = LittleEndian.getUShort(binary, position)
    return LocalTimeValue(
        length = 2,
        hour = HourField.evaluate(value).toInt(),
        minute = MinuteField.evaluate(value).toInt(),
        second = SecondField.evaluate(value).toInt() * SECOND_RESOLUTION,
        nanosecond = 0,
    )
}

/**
 * Interprets a DOS date and time.
 */
internal fun interpretDosDateTime(binary: Binary, position: Long): LocalDateTimeValue {
    val date = interpretDosDate(binary, position + 2)
    val time = interpretDosTime(binary, position)
    return LocalDateTimeValue(date, time)
}
