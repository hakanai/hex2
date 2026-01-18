package garden.ephemeral.hex.interpreters.dates

import garden.ephemeral.hex.interpreters.AbstractValue
import garden.ephemeral.hex.interpreters.Value
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * A value carrying an offset from an epoch.
 */
@OptIn(ExperimentalTime::class)
interface InstantValue : Value {
    /**
     * A fixed starting point for a given time system.
     *
     * This will generally be the same for all instants coming from the same interpreter.
     *
     * For instance, the UNIX epoch is 00:00:00 on the 1st of January 1970.
     */
    val epoch: Epoch

    /**
     * The offset from the epoch.
     */
    val offset: UnnormalizedDuration

    /**
     * Gets the value as a Kotlin instant.
     *
     * @return the instant.
     */
    fun toKotlinInstant(): Instant {
        // Duration has a precision bug where the calculation ends up
        // off by milliseconds. Using a list of durations and adding them to
        // the instant one by one avoids this.

        return offset.atomics().fold(epoch.toKotlinInstant()) { acc, atomic ->
            acc.plus(atomic.value, atomic.units, TimeZone.UTC)
        }

//        return offset.toKotlinDurations().fold(initial = epoch.toKotlinInstant(), operation = Instant::plus)
    }
}

@OptIn(ExperimentalTime::class)
private data class InstantValueImpl(
    override val length: Long,
    override val epoch: Epoch,
    override val offset: UnnormalizedDuration,
) : AbstractValue(), InstantValue {
    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("epoch", epoch)
        add("offset", offset)
    }
}

/**
 * Creates a simple [InstantValue] from the provided values.
 */
fun InstantValue(
    length: Long,
    epoch: Epoch,
    offset: UnnormalizedDuration,
): InstantValue = InstantValueImpl(
    length = length,
    epoch = epoch,
    offset = offset,
)
