package garden.ephemeral.hex.interpreters

/**
 * An interpreter with a fixed length.
 * 
 * @param V the value type.
 */
interface FixedLengthInterpreter<V : Value> : Interpreter<V> {
    /**
     * Gets the length of values returned from this interpreter.
     * 
     * @return the length of values returned from this interpreter.
     */
    val valueLength: Long
}
