package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractInterpreter

/**
 * Interpreter for binary string values.
 */
class BinaryStringInterpreter : AbstractInterpreter<BinaryStringValue>(
    identifier = "binstring",
    type = BinaryStringValue::class
) {
    override fun interpret(binary: Binary, position: Long, length: Long): BinaryStringValue {
        require(length <= Int.MAX_VALUE) { "Strings cannot be longer than Integer.MAX_VALUE: $length" }

        return SimpleBinaryStringValue(binary.slice(position, length))
    }
}
