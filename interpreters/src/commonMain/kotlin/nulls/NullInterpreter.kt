package garden.ephemeral.hex.interpreters.nulls

import garden.ephemeral.hex.interpreters.Interpreter

/**
 * An interpreter which can mark a range as meaning nothing.  Useful for
 * when you have a non-semantic comment with no value, such as "reserved",
 * or "I don't know what this is."
 */
val NullInterpreter: Interpreter<NullValue> = Interpreter(
    identifier = "null",
) { _, _, length ->
    NullValue(length)
}
