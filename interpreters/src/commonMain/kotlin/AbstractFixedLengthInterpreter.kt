package garden.ephemeral.hex.interpreters

import garden.ephemeral.hex.binary.Binary
import kotlin.reflect.KClass

/**
 * Base convenience class for implementing fixed-length interpreters.
 * 
 * @param V the value type.
 */
abstract class AbstractFixedLengthInterpreter<V : Value> protected constructor(
    name: String,
    valueType: KClass<V>,
    override val valueLength: Long,
) : AbstractInterpreter<V>(identifier = name, type = valueType), FixedLengthInterpreter<V> {

    /**
     * Interprets the value for a range.
     * 
     * @param binary the binary.
     * @param position the position of the start of the value.
     * @return the value.
     */
    protected abstract fun interpret(binary: Binary, position: Long): V

    final override fun interpret(binary: Binary, position: Long, length: Long): V {
        require(length == valueLength) {
            "Only supports values of length $valueLength but got $length"
        }

        return interpret(binary, position)
    }
}
