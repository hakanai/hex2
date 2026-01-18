package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.LittleEndian
import garden.ephemeral.hex.interpreters.util.UnsignedOperations
import kotlinx.datetime.DateTimeUnit

/**
 * Interpreter for Lotus Notes `TIMEDATE` values.
 */
internal object NotesTimeDateInterpreter : AbstractFixedLengthInterpreter<InstantValue>(
    "notes_time_date",
    InstantValue::class,
    8
) {
    private val TimeOffsetUnits = DateTimeUnit.MILLISECOND * 10

    // The breakdown of Innards[1]:
    // The 24 low-order bits contain the Julian Day, the number of days since January 1, 4713 BC.
    // Note that this is different from the Julian calendar! The Julian Day was originally devised as an aid to astronomers.
    // Since only days are counted, weeks, months, and years are ignored in calculations.
    // The Julian Day is defined to begin at noon; for simplicity, Notes assumes that the day begins at midnight.
    private val JulianDayField = UnsignedOperations.OfUInt.lowest(numBits = 24)

    // The high-order byte, bits 31-24, encodes the time zone and Daylight Savings Time information.

    // Bits 29-28 contain the number of 15-minute intervals in the difference."
    private val ZoneQuarterHoursField = JulianDayField.next(numBits = 2)

    // Bits 27-24 contain the number of hours difference between the time zone and Greenwich mean time
    private val ZoneHoursField = ZoneQuarterHoursField.next(numBits = 4)

    // Bit 30 is set if the time zone is east of Greenwich Mean Time.
    private val IsZoneEastOfGMTField = ZoneHoursField.next(numBits = 1)

    // Bit 31 is set if Daylight Savings Time is observed.
    private val IsZoneInDSTField = IsZoneEastOfGMTField.next(numBits = 1)

    override fun interpret(binary: Binary, position: Long): InstantValue {
        // typedef struct tagTIMEDATE {
        //    DWORD Innards[2];
        // } TIMEDATE;

        val timeValue = LittleEndian.getUInt(binary, position)
        val dateValue = LittleEndian.getUInt(binary, position + 4)

        // > The first DWORD, Innards[0], contains the number of hundredths of seconds since midnight,
        // > Greenwich mean time.
        // > The date and the time zone and Daylight Savings Time settings are encoded in Innards[1].
        // TODO: Actually expose that time zone value

        val julianDays = JulianDayField.evaluate(dateValue).toLong()

        val dayOffset = UnnormalizedDuration(value = julianDays, units = DateTimeUnit.DAY)
        val timeOffset = UnnormalizedDuration(value = timeValue.toLong(), units = TimeOffsetUnits)

        return InstantValue(
            length = 8,
            epoch = Epoch.Julian,
            offset = dayOffset + timeOffset,
        )
    }
}
