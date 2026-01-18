package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractInterpreter

/**
 * Interpreter for null-terminated binary string values.
 */
class BinaryStringzInterpreter : AbstractInterpreter<BinaryStringValue>(
    identifier = "binstringz",
    type = BinaryStringValue::class
) {
    override fun interpret(binary: Binary, position: Long, length: Long): BinaryStringValue {
        require(length <= Int.MAX_VALUE) { "Strings cannot be longer than Integer.MAX_VALUE: $length" }

        var actualLength: Long = 0
        while (actualLength < length && binary.read(actualLength).toInt() != 0) {
            actualLength++
        }

        return SimpleBinaryStringValue(binary.slice(position, actualLength))
    }
}
