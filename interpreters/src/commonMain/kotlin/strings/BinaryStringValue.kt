package garden.ephemeral.hex.interpreters.strings

import garden.ephemeral.hex.interpreters.Value

/**
 * A binary string value.
 */
interface BinaryStringValue : Value {
    /**
     * Gets the value as a string.
     * Since the encoding is unknown, the results will be pretty arbitrary.
     */
    val asString: String

}
