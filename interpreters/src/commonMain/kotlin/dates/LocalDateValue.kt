package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.AbstractValue
import garden.ephemeral.hex.interpreters.Value
import kotlinx.datetime.LocalDate

/**
 * A value carrying a date (and not a time.)
 */
interface LocalDateValue : Value {
    /**
     * The year.
     */
    val year: Int

    /**
     * The month.
     */
    val month: Int

    /**
     * The day.
     */
    val day: Int

    /**
     * Gets the value as a KotlinX local date.
     *
     * @return the local date.
     */
    fun toKotlinXLocalDate(): LocalDate = LocalDate(year = year, month = month, day = day)
}

private data class LocalDateValueImpl(
    override val length: Long,
    override val year: Int,
    override val month: Int,
    override val day: Int,
) : AbstractValue(), LocalDateValue {
    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("year", year)
        add("month", month)
        add("day", day)
    }
}

/**
 * Creates a simple [LocalDateValue] from the provided values.
 */
fun LocalDateValue(
    length: Long,
    year: Int,
    month: Int,
    day: Int,
): LocalDateValue = LocalDateValueImpl(
    length = length,
    year = year,
    month = month,
    day = day,
)
