package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.LocalDateTimeValue
import garden.ephemeral.hex.interpreters.dates.LocalDateValue
import garden.ephemeral.hex.interpreters.dates.LocalTimeValue
import garden.ephemeral.hex.interpreters.util.LittleEndian

/**
 * Interpreter for Windows NT `SYSTEMTIME` values, which are used in a number of other formats.
 */
internal object WindowsSystemTimeInterpreter : AbstractFixedLengthInterpreter<LocalDateTimeValue>(
    name = "win_system_time",
    valueType = LocalDateTimeValue::class,
    valueLength = 16
) {
    override fun interpret(binary: Binary, position: Long): LocalDateTimeValue {
        // typedef struct _SYSTEMTIME {
        //     WORD wYear;
        //     WORD wMonth;
        //     WORD wDayOfWeek;
        //     WORD wDay;
        //     WORD wHour;
        //     WORD wMinute;
        //     WORD wSecond;
        //     WORD wMilliseconds;
        // } SYSTEMTIME;

        return LocalDateTimeValue(
            date = LocalDateValue(
                length = 8,
                year = LittleEndian.getUShort(binary, position).toInt(),
                month = LittleEndian.getUShort(binary, position + 2).toInt(),
                // Skips wDayOfWeek at position + 4
                day = LittleEndian.getUShort(binary, position + 6).toInt(),
            ),
            time = LocalTimeValue(
                length = 8,
                hour = LittleEndian.getUShort(binary, position + 8).toInt(),
                minute = LittleEndian.getUShort(binary, position + 10).toInt(),
                second = LittleEndian.getUShort(binary, position + 12).toInt(),
                nanosecond = LittleEndian.getUShort(binary, position + 14).toInt(),
            )
        )
    }
}
