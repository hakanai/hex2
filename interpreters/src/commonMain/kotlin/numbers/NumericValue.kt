package garden.ephemeral.hex.interpreters.numbers

import garden.ephemeral.hex.interpreters.AbstractValue
import garden.ephemeral.hex.interpreters.Value

/**
 * A value which is essentially a [Number]...
 *
 * Except,
 * - We can't subclass both [AbstractValue] and [Number], so implementations
 *   are forced to delegate instead
 * - Kotlin-defined unsigned types (which make up half the ones we use)
 *   don't extend [Number] anyway
 *
 * So we provide [asNumber] to get the numeric value, but callers won't be
 * able to do much with that at present, other than compare them, or print them.
 *
 * Some day we hope Kotlin will do something like what .NET did and introduce
 * interfaces for the useful methods on numbers.
 *
 * @param N the type of the contained numeric value.
 */
interface NumericValue<N : Comparable<N>> : Value {
    /**
     * The numeric value, as a basic numeric type.
     * (Often, though not always, primitive.)
     */
    val value: N
}
