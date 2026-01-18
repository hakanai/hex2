package garden.ephemeral.hex.interpreters

import garden.ephemeral.hex.binary.Binary
import kotlin.reflect.KClass

/**
 * An interpreter with a fixed length.
 * 
 * @param V the type of value this interpreter interprets.
 */
interface FixedLengthInterpreter<V : Value> : Interpreter<V> {
    /**
     * Gets the length of values returned from this interpreter.
     * 
     * @return the length of values returned from this interpreter.
     */
    val valueLength: Long
}

private class FixedLengthInterpreterImpl<V : Value>(
    identifier: String,
    valueType: KClass<V>,
    override val valueLength: Long,
    private val interpretFunc: (Binary, Long) -> V,
) : AbstractInterpreter<V>(identifier, valueType), FixedLengthInterpreter<V> {
    override fun interpret(binary: Binary, position: Long, length: Long): V {
        require(length == valueLength) {
            "Only supports values of length $valueLength but got $length"
        }

        return interpretFunc(binary, position)
    }
}

/**
 * Creates a simple [FixedLengthInterpreter] from the provided values.
 *
 * @param V the type of value this interpreter interprets.
 * @param identifier the identifier for this interpreter.
 * @param valueType the type of value this interpreter interprets.
 * @param valueLength the length of values this interpreter interprets.
 * @param interpretFunc the function to use for interpreting values.
 * @return the newly created interpreter.
 */
fun <V : Value> FixedLengthInterpreter(
    identifier: String,
    valueType: KClass<V>,
    valueLength: Long,
    interpretFunc: (binary: Binary, position: Long) -> V,
): FixedLengthInterpreter<V> = FixedLengthInterpreterImpl(
    identifier = identifier,
    valueType = valueType,
    valueLength = valueLength,
    interpretFunc = interpretFunc
)

/**
 * Creates a simple [FixedLengthInterpreter] from the provided values.
 *
 * This overload infers `valueType` based on the other parameters.
 *
 * @param V the type of value this interpreter interprets.
 * @param identifier the identifier for this interpreter.
 * @param valueLength the length of values this interpreter interprets.
 * @param interpretFunc the function to use for interpreting values.
 * @return the newly created interpreter.
 */
inline fun <reified V : Value> FixedLengthInterpreter(
    identifier: String,
    valueLength: Long,
    noinline interpretFunc: (binary: Binary, position: Long) -> V,
): FixedLengthInterpreter<V> = FixedLengthInterpreter(
    identifier = identifier,
    valueType = V::class,
    valueLength = valueLength,
    interpretFunc = interpretFunc,
)
