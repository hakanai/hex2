package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.AbstractValue
import kotlinx.datetime.LocalDateTime

/**
 * An interface carrying a date and a time.
 */
interface LocalDateTimeValue : LocalDateValue, LocalTimeValue {
    /**
     * Gets the value as a KotlinX local date-time.
     *
     * @return the local date-time.
     */
    fun toKotlinXLocalDateTime(): LocalDateTime = LocalDateTime(
        year = year, month = month, day = day,
        hour = hour, minute = minute, second = second, nanosecond = nanosecond
    )
}

private data class LocalDateTimeValueImpl(
    override val length: Long,
    override val year: Int,
    override val month: Int,
    override val day: Int,
    override val hour: Int,
    override val minute: Int,
    override val second: Int,
    override val nanosecond: Int,
) : AbstractValue(), LocalDateTimeValue {
    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("year", year)
        add("month", month)
        add("day", day)
        add("hour", hour)
        add("minute", minute)
        add("second", second)
        add("nanosecond", nanosecond)
    }
}

/**
 * Creates a simple [LocalDateTimeValue] from the provided values.
 */
fun LocalDateTimeValue(
    length: Long,
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
    nanosecond: Int,
): LocalDateTimeValue = LocalDateTimeValueImpl(
    length = length,
    year = year,
    month = month,
    day = day,
    hour = hour,
    minute = minute,
    second = second,
    nanosecond = nanosecond,
)

/**
 * Creates a simple [LocalDateTimeValue] from the provided values.
 */
fun LocalDateTimeValue(
    length: Long,
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: Int,
): LocalDateTimeValue = LocalDateTimeValue(
    length = length,
    year = year,
    month = month,
    day = day,
    hour = hour,
    minute = minute,
    second = second,
    nanosecond = 0,
)

/**
 * Creates a simple [LocalDateTimeValue] from the provided date and time.
 */
fun LocalDateTimeValue(
    date: LocalDateValue,
    time: LocalTimeValue,
): LocalDateTimeValue = LocalDateTimeValue(
    length = date.length + time.length,
    year = date.year,
    month = date.month,
    day = date.day,
    hour = time.hour,
    minute = time.minute,
    second = time.second,
    nanosecond = time.nanosecond,
)
