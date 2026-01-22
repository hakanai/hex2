package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.LocalDateTimeValue
import garden.ephemeral.hex.interpreters.dates.LocalDateValue
import garden.ephemeral.hex.interpreters.dates.LocalTimeValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.LittleEndian
import kotlinx.datetime.DateTimeUnit
import kotlin.math.abs

private val FileTimeOffsetUnits = DateTimeUnit.NANOSECOND * 100

private const val NANOS_PER_TIME_UNIT = 100
private const val TIME_UNITS_PER_MILLISECOND = 10000

/**
 * Interprets Windows NT `FILETIME` values, which are used in a number of other formats.
 */
internal fun interpretWindowsFileTime(binary: Binary, position: Long): InstantValue {
    // Value is the number of 100-nanosecond intervals since January 1, 1601 (UTC)
    val value = LittleEndian.getSInt64(binary, position)

    val offset = UnnormalizedDuration(value = value, units = FileTimeOffsetUnits)

    return InstantValue(
        length = 8,
        epoch = Epoch.WindowsFileTime,
        offset = offset,
    )
}

/**
 * Interprets Windows NT `SYSTEMTIME` values, which are used in a number of other formats.
 */
fun interpretWindowsSystemTime(binary: Binary, position: Long): LocalDateTimeValue {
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
            year = LittleEndian.getUInt16(binary, position).toInt(),
            month = LittleEndian.getUInt16(binary, position + 2).toInt(),
            // Skips wDayOfWeek at position + 4
            day = LittleEndian.getUInt16(binary, position + 6).toInt(),
        ),
        time = LocalTimeValue(
            length = 8,
            hour = LittleEndian.getUInt16(binary, position + 8).toInt(),
            minute = LittleEndian.getUInt16(binary, position + 10).toInt(),
            second = LittleEndian.getUInt16(binary, position + 12).toInt(),
            nanosecond = LittleEndian.getUInt16(binary, position + 14).toInt(),
        )
    )
}

private const val NANOSECONDS_PER_DAY: Long = 86_400_000_000_000L

/**
 * Interprets for Windows OLE `VT_DATE` / `PT_APPTIME` values, common in Office formats, MAPI, etc.
 */
internal fun interpretWindowsOLEDate(binary: Binary, position: Long): InstantValue {
    // value is the number of days since December 30, 1899.
    val value = Double.fromBits(LittleEndian.getSInt64(binary, position))

    val integerPart = value.toLong()
    val fractionalPart = value - integerPart

    // TODO: What we're doing here is breaking a single value apart into two values again,
    //       so I think we want another kind of UnnormalizedDuration which takes Double?
    val dayOffset = UnnormalizedDuration(
        value = integerPart,
        units = DateTimeUnit.DAY,
    )

    // When the value is negative, the whole part of the number becomes the day offset, i.e. -1.5
    // would be 0.5 of a day after December 29, 1899. So when the value is negative, you have
    // to round up instead of down and then use the absolute value of the remainder of the day.
    //
    // http://blogs.msdn.com/b/ericlippert/archive/2003/09/16/eric-s-complete-guide-to-vt-date.aspx
    //
    // This article also says that the OS rounds the remainder to 0.5 seconds, but since we're pulling
    // out the actual value, there is a conscious decision to keep the precision which was present.

    val nanosecondOffset = UnnormalizedDuration(
        value = (abs(fractionalPart) * NANOSECONDS_PER_DAY).toLong(),
        units = DateTimeUnit.NANOSECOND,
    )

    return InstantValue(
        length = 8,
        epoch = Epoch.OLE,
        offset = dayOffset + nanosecondOffset,
    )
}
