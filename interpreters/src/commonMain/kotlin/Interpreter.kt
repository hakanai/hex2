package garden.ephemeral.hex.interpreters

import garden.ephemeral.hex.binary.Binary
import kotlin.reflect.KClass

/**
 * Interface for interpretation of a sequence of binary as some typed value.
 * 
 * @param V the value type.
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
