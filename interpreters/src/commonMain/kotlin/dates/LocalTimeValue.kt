package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.AbstractValue
import garden.ephemeral.hex.interpreters.Value
import kotlinx.datetime.LocalTime

/**
 * A value carrying a time (and not a date.)
 */
interface LocalTimeValue : Value {
    /**
     * The hour.
     */
    val hour: Int

    /**
     * The minute.
     */
    val minute: Int

    /**
     * The second.
     */
    val second: Int

    /**
     * The nanosecond (0 to 999,999,999)
     */
    val nanosecond: Int

    /**
     * Gets the value as a KotlinX local time.
     *
     * @return the local time.
     */
    fun toKotlinXLocalTime(): LocalTime = LocalTime(hour = hour, minute = minute, second = second, nanosecond = nanosecond)
}

private data class SimpleLocalTimeValue(
    override val length: Long,
    override val hour: Int,
    override val minute: Int,
    override val second: Int,
    override val nanosecond: Int,
) : AbstractValue(), LocalTimeValue {
    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("hour", hour)
        add("minute", minute)
        add("second", second)
        add("nanosecond", nanosecond)
    }
}

/**
 * Creates a simple [LocalTimeValue] from the provided values.
 */
fun LocalTimeValue(
    length: Long,
    hour: Int,
    minute: Int,
    second: Int,
    nanosecond: Int,
): LocalTimeValue = SimpleLocalTimeValue(
    length = length,
    hour = hour,
    minute = minute,
    second = second,
    nanosecond = nanosecond,
)
