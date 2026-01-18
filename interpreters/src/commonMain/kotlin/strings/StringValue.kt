package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.interpreters.Value

/**
 * A string value.
 */
interface StringValue : Value {
    /**
     * Gets the value as a string.
     */
    val asString: String
}
