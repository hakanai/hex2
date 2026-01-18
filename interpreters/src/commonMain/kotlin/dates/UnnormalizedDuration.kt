package garden.ephemeral.hex.interpreters.dates

import kotlinx.datetime.DateTimeUnit

/**
 * Represents a duration, _either_ as:
 * - a single value and the units used for that value, or
 * - multiple durations which are effectively summed.
 *
 * Unlike standard library implementations of durations, we don't normalize
 * the value unless you tell us to convert it to a Kotlin one.
 * Not even if you add two durations with the same units.
 */
sealed interface UnnormalizedDuration {

    /**
     * Adds a duration to this one.
     *
     * @param other the other duration.
     * @return the composite duration.
     */
    operator fun plus(other: UnnormalizedDuration): UnnormalizedDuration

    /**
     * Creates a sequence of all [Atomic]s which make up this duration.
     */
    fun atomics(): Sequence<Atomic>

    /**
     * An unnormalized duration which is atomic, i.e., composed of a single value and its units.
     */
    sealed interface Atomic : UnnormalizedDuration {
        /**
         * The raw value.
         */
        val value: Long

        /**
         * The units of the value.
         */
        val units: DateTimeUnit
    }

    /**
     * An unnormalized duration which is composite, i.e., composed of multiple atomic ones.
     */
    sealed interface Composite : UnnormalizedDuration {
        /**
         * The individual components of the composite.
         */
        val components: List<Atomic>
    }
}

private data class AtomicImpl(
    override val value: Long,
    override val units: DateTimeUnit,
) : UnnormalizedDuration.Atomic {
    override fun plus(other: UnnormalizedDuration): UnnormalizedDuration.Composite = when (other) {
        is UnnormalizedDuration.Atomic -> CompositeImpl(components = listOf(this, other))
        is UnnormalizedDuration.Composite -> CompositeImpl(components = listOf(this) + other.components)
    }

    override fun atomics(): Sequence<UnnormalizedDuration.Atomic> = sequenceOf(this)
}

/**
 * Representation used when it's the sum of multiple values.
 *
 * @param components the list of values.
 */
private data class CompositeImpl(
    override val components: List<UnnormalizedDuration.Atomic>,
) : UnnormalizedDuration.Composite {
    override fun plus(other: UnnormalizedDuration): UnnormalizedDuration.Composite = when (other) {
        is UnnormalizedDuration.Atomic -> CompositeImpl(components = components + other)
        is UnnormalizedDuration.Composite -> CompositeImpl(components = components + other.components)
    }

    override fun atomics(): Sequence<UnnormalizedDuration.Atomic> = components.asSequence()
}

/**
 * Creates a duration for a single value and its units.
 *
 * @param value the raw duration value.
 * @param units the units that value is in.
 * @return an unnormalized duration.
 */
fun UnnormalizedDuration(
    value: Long,
    units: DateTimeUnit,
): UnnormalizedDuration = AtomicImpl(value = value, units = units)
