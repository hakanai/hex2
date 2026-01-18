package garden.ephemeral.hex.interpreters

/**
 * An interpreted value.
 */
interface Value {
    /**
     * The length of the value, in bytes.
     */
    // TODO: Rename to `byteSize` (after interpreters and related modules all work)
    val length: Long
}
