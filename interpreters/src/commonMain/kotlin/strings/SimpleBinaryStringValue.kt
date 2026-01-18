package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractValue

/**
 * Simple implementation of a binary string value.
 */
class SimpleBinaryStringValue(private val binary: Binary) : AbstractValue(), BinaryStringValue {
    override val length: Long get() = binary.length()

    override val asString: String
        get() = StringInterpreters.UTF_8.interpret(binary, 0, binary.length()).asString

    override fun dumpDiagnostics(add: (name: String, value: Any) -> Unit) {
        add("value", asString)
    }
}
