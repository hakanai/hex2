package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.interpretCTimeBE32
import garden.ephemeral.hex.interpreters.dates.impl.interpretCTimeBE64
import garden.ephemeral.hex.interpreters.dates.impl.interpretCTimeLE32
import garden.ephemeral.hex.interpreters.dates.impl.interpretCTimeLE64
import garden.ephemeral.hex.interpreters.dates.impl.interpretDosDate
import garden.ephemeral.hex.interpreters.dates.impl.interpretDosDateTime
import garden.ephemeral.hex.interpreters.dates.impl.interpretDosTime
import garden.ephemeral.hex.interpreters.dates.impl.interpretJavaTime
import garden.ephemeral.hex.interpreters.dates.impl.interpretLotusNotesTimeDate
import garden.ephemeral.hex.interpreters.dates.impl.interpretMacClassicInstant
import garden.ephemeral.hex.interpreters.dates.impl.interpretMacNSDateInstant
import garden.ephemeral.hex.interpreters.dates.impl.interpretWindowsFileTime
import garden.ephemeral.hex.interpreters.dates.impl.interpretWindowsOLEDate
import garden.ephemeral.hex.interpreters.dates.impl.interpretWindowsSystemTime

/**
 * Convenience class holding a bunch of instances to date interpreters.
 */
object DateTimeInterpreters {
    /**
     * Interpreter for 32-bit C `time_t` values (big endian).
     */
    val C_TIME32_BE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "c_time32_be",
        valueLength = 4,
        interpretFunc = ::interpretCTimeBE32,
    )

    /**
     * Interpreter for 32-bit C `time_t` values (little endian).
     */
    val C_TIME32_LE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "c_time64_be",
        valueLength = 8,
        interpretFunc = ::interpretCTimeLE32,
    )

    /**
     * Interpreter for 64-bit C `time_t` values (big endian).
     */
    val C_TIME64_BE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "c_time32_le",
        valueLength = 4,
        interpretFunc = ::interpretCTimeBE64,
    )

    /**
     * Interpreter for 64-bit C `time_t` values (little endian).
     */
    val C_TIME64_LE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "c_time64_le",
        valueLength = 8,
        interpretFunc = ::interpretCTimeLE64,
    )

    /**
     * Interpreter for Java time values.
     */
    val JAVA_TIME: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "java_time",
        valueLength = 8,
        interpretFunc = ::interpretJavaTime,
    )

    /**
     * Interpreter for MS-DOS dates.
     */
    val DOS_DATE: FixedLengthInterpreter<LocalDateValue> = FixedLengthInterpreter(
        identifier = "dos_date",
        valueLength = 2,
        interpretFunc = ::interpretDosDate,
    )

    /**
     * Interpreter for MS-DOS times.
     */
    val DOS_TIME: FixedLengthInterpreter<LocalTimeValue> = FixedLengthInterpreter(
        identifier = "dos_time",
        valueLength = 2,
        interpretFunc = ::interpretDosTime,
    )

    /**
     * Interpreter for MS-DOS date and time.
     */
    val DOS_DATE_TIME: FixedLengthInterpreter<LocalDateTimeValue> = FixedLengthInterpreter(
        identifier = "dos_date_time",
        valueLength = 4,
        interpretFunc = ::interpretDosDateTime,
    )

    /**
     * Interpreter for Windows NT `FILETIME` values, which are used in a number of other formats.
     */
    val WINDOWS_FILE_TIME: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "win_file_time",
        valueLength = 8,
        interpretFunc = ::interpretWindowsFileTime,
    )

    /**
     * Interpreter for Windows NT `SYSTEMTIME` values, which are used in a number of other formats.
     */
    val WINDOWS_SYSTEM_TIME: FixedLengthInterpreter<LocalDateTimeValue> = FixedLengthInterpreter(
        identifier = "win_system_time",
        valueLength = 16,
        interpretFunc = ::interpretWindowsSystemTime,
    )

    /**
     * Interpreter for Windows OLE `VT_DATE` / `PT_APPTIME` values, common in Office formats, MAPI, etc.
     */
    val WINDOWS_OLE_DATE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "win_ole_date",
        valueLength = 8,
        interpretFunc = ::interpretWindowsOLEDate
    )

    /**
     * Interpreter for NeXTSTEP/Mac OS X `NSDate` / `CFDateRef` values.
     */
    val MAC_NS_DATE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "mac_osx_nsdate",
        valueLength = 8,
        interpretFunc = ::interpretMacNSDateInstant,
    )

    /**
     * Interpreter for classic macOS (up to v9) date values.
     */
    val MAC_CLASSIC_DATE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "mac_classic_date",
        valueLength = 4,
        interpretFunc = ::interpretMacClassicInstant,
    )

    /**
     * Interpreter for Lotus Notes `TIMEDATE` values.
     */
    val NOTES_TIME_DATE: FixedLengthInterpreter<InstantValue> = FixedLengthInterpreter(
        identifier = "notes_time_date",
        valueLength = 8,
        interpretFunc = ::interpretLotusNotesTimeDate,
    )
}
