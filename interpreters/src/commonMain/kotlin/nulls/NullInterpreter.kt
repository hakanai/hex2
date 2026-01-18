package garden.ephemeral.hex.interpreters.nulls

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.AbstractInterpreter

/**
 * An interpreter which can mark a range as meaning nothing.  Useful for
 * when you have a non-semantic comment with no value, such as "reserved",
 * or "I don't know what this is."
 */
object NullInterpreter : AbstractInterpreter<NullValue>(identifier = "null", type = NullValue::class) {
    override fun interpret(binary: Binary, position: Long, length: Long): NullValue {
        return NullValue(length)
    }
}
