package garden.ephemeral.hex.interpreters.numbers

import garden.ephemeral.hex.interpreters.AbstractValue

/**
 * An implementation of [NumericValue] where the value is just passed in.
 *
 * @param N the type of the contained numeric value.
 * @property length the length of the value in bytes.
 * @property value the contained numeric value.
 */
open class SimpleNumericValue<N : Comparable<N>>(
    final override val length: Long,
    final override val value: N,
) : AbstractValue(), NumericValue<N> {

    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("value", value)
    }
}
