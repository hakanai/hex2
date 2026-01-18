package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.interpreters.AbstractValue

/**
 * Simple implementation of a string value.
 */
class SimpleStringValue(string: String, private val byteLength: Long) : AbstractValue(), StringValue {
    override val length: Long get() = byteLength

    override val asString: String = string

    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("value", asString)
    }
}
