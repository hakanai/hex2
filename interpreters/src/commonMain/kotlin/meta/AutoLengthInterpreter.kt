package garden.ephemeral.hex.interpreters.meta

import garden.ephemeral.hex.binary.Binary
import garden.ephemeral.hex.interpreters.FixedLengthInterpreter
import garden.ephemeral.hex.interpreters.Interpreter
import garden.ephemeral.hex.interpreters.Value
import kotlin.reflect.KClass

/**
 * An interpreter containing multiple interpreters where each has a different length.
 * 
 * The appropriate interpreter will automatically be selected based on the length of
 * the value being interpreted.
 */
internal class AutoLengthInterpreter(
    override val identifier: String,
    interpreters: Collection<FixedLengthInterpreter<*>>
) : Interpreter<Value> {
    private val interpretersByLength = interpreters.associateBy { it.valueLength }

    constructor(name: String, vararg interpreters: FixedLengthInterpreter<*>) :
            this(name, interpreters.toList())

    // can't be any more specific unless there happened to be a common superclass to them.
    override val type: KClass<Value> get() = Value::class

    override fun interpret(binary: Binary, position: Long, length: Long): Value {
        val interpreter: Interpreter<*> = requireNotNull(interpretersByLength[length]) {
            "Only supports values of lengths ${interpretersByLength.keys} but got $length"
        }
        return interpreter.interpret(binary, position, length)
    }
}
