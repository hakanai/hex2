package garden.ephemeral.hex.interpreters

import garden.ephemeral.hex.binary.Binary
import kotlin.reflect.KClass

/**
 * Interface for interpretation of a sequence of binary as some typed value.
 * 
 * @param V the type of value this interpreter interprets.
 */
interface Interpreter<V : Value> {
    /**
     * A short identifier that uniquely names the interpreter.
     */
    val identifier: String

    /**
     * The type of the interpreted values.
     */
    val type: KClass<V>

    /**
     * Interprets the value for a range.
     * 
     * @param binary the binary.
     * @param position the position of the start of the value.
     * @param length the length of the value to interpret.
     * @return the value.
     */
    fun interpret(binary: Binary, position: Long, length: Long): V
}

private class InterpreterImpl<V : Value>(
    identifier: String,
    valueType: KClass<V>,
    private val interpretFunc: (binary: Binary, position: Long, length: Long) -> V,
) : AbstractInterpreter<V>(identifier, valueType) {
    override fun interpret(binary: Binary, position: Long, length: Long): V =
        interpretFunc(binary, position, length)
}

/**
 * Creates a simple [Interpreter] from the provided values.
 *
 * @param V the type of value this interpreter interprets.
 * @param identifier the identifier for this interpreter.
 * @param valueType the type of value this interpreter interprets.
 * @param interpretFunc the function to use for interpreting values.
 * @return the newly created interpreter.
 */
fun <V : Value> Interpreter(
    identifier: String,
    valueType: KClass<V>,
    interpretFunc: (binary: Binary, position: Long, length: Long) -> V,
): Interpreter<V> = InterpreterImpl(
    identifier = identifier,
    valueType = valueType,
    interpretFunc = interpretFunc
)

/**
 * Creates a simple [Interpreter] from the provided values.
 *
 * This overload infers `valueType` based on the other parameters.
 *
 * @param V the type of value this interpreter interprets.
 * @param identifier the identifier for this interpreter.
 * @param interpretFunc the function to use for interpreting values.
 * @return the newly created interpreter.
 */
inline fun <reified V : Value> Interpreter(
    identifier: String,
    noinline interpretFunc: (binary: Binary, position: Long, length: Long) -> V,
): Interpreter<V> = Interpreter(
    identifier = identifier,
    valueType = V::class,
    interpretFunc = interpretFunc,
)
