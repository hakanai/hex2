package garden.ephemeral.hex.interpreters

import kotlin.reflect.KClass

/**
 * Base convenience class for implementing interpreters.
 *
 * @param V the value type.
 */
abstract class AbstractInterpreter<V : Value> protected constructor(
    override val identifier: String,
    override val type: KClass<V>
) : Interpreter<V> {
    final override fun toString(): String {
        return this.identifier
    }
}