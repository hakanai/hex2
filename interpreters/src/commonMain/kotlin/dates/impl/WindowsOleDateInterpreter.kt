package garden.ephemeral.hex.interpreters.dates.impl

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractFixedLengthInterpreter
import garden.ephemeral.hex.interpreters.dates.Epoch
import garden.ephemeral.hex.interpreters.dates.InstantValue
import garden.ephemeral.hex.interpreters.dates.UnnormalizedDuration
import garden.ephemeral.hex.interpreters.util.LittleEndian
import kotlinx.datetime.DateTimeUnit
import kotlin.math.abs

/**
 * Interpreter for Windows OLE `VT_DATE` / `PT_APPTIME` values, common in Office formats, MAPI, etc.
 */
internal object WindowsOleDateInterpreter : AbstractFixedLengthInterpreter<InstantValue>(
    name = "win_ole_date",
    valueType = InstantValue::class,
    valueLength = 8,
) {
    private const val NANOSECONDS_PER_DAY: Long = 86_400_000_000_000L

    override fun interpret(binary: Binary, position: Long): InstantValue {
        // value is the number of days since December 30, 1899.
        val value = Double.fromBits(LittleEndian.getLong(binary, position))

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
}
