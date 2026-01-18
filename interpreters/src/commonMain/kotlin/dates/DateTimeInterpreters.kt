package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.CTimeInterpreterBE32
import garden.ephemeral.hex.interpreters.dates.impl.CTimeInterpreterBE64
import garden.ephemeral.hex.interpreters.dates.impl.CTimeInterpreterLE32
import garden.ephemeral.hex.interpreters.dates.impl.CTimeInterpreterLE64
import garden.ephemeral.hex.interpreters.dates.impl.DosDateInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.DosDateTimeInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.DosTimeInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.JavaTimeInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.MacClassicDateInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.MacNSDateInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.NotesTimeDateInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.WindowsFileTimeInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.WindowsOleDateInterpreter
import garden.ephemeral.hex.interpreters.dates.impl.WindowsSystemTimeInterpreter

/**
 * Convenience class holding a bunch of instances to date interpreters.
 */
object DateTimeInterpreters {
    val C_TIME32_BE: FixedLengthInterpreter<InstantValue> = CTimeInterpreterBE32
    val C_TIME32_LE: FixedLengthInterpreter<InstantValue> = CTimeInterpreterLE32
    val C_TIME64_BE: FixedLengthInterpreter<InstantValue> = CTimeInterpreterBE64
    val C_TIME64_LE: FixedLengthInterpreter<InstantValue> = CTimeInterpreterLE64
    val JAVA_TIME: FixedLengthInterpreter<InstantValue> = JavaTimeInterpreter
    val DOS_DATE: FixedLengthInterpreter<LocalDateValue> = DosDateInterpreter
    val DOS_TIME: FixedLengthInterpreter<LocalTimeValue> = DosTimeInterpreter
    val DOS_DATE_TIME: FixedLengthInterpreter<LocalDateTimeValue> = DosDateTimeInterpreter
    val WINDOWS_FILE_TIME: FixedLengthInterpreter<InstantValue> = WindowsFileTimeInterpreter
    val WINDOWS_SYSTEM_TIME: FixedLengthInterpreter<LocalDateTimeValue> = WindowsSystemTimeInterpreter
    val WINDOWS_OLE_DATE: FixedLengthInterpreter<InstantValue> = WindowsOleDateInterpreter
    val MAC_NS_DATE: FixedLengthInterpreter<InstantValue> = MacNSDateInterpreter
    val MAC_CLASSIC_DATE: FixedLengthInterpreter<InstantValue> = MacClassicDateInterpreter
    val NOTES_TIME_DATE: FixedLengthInterpreter<InstantValue> = NotesTimeDateInterpreter
}

