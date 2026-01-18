package garden.ephemeral.hex.interpreters.nulls

import garden.ephemeral.hex.interpreters.AbstractValue

/**
 * A value with no meaning.
 */
class NullValue(override val length: Long) : AbstractValue() {
    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        // Nothing interesting to say
    }
}
