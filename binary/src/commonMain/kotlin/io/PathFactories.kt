package garden.ephemeral.hex.binary.io

/**
 * Creates a [Path] from its components.
 *
 * Any of the path components provided may have internal path separators, and those
 * separators will be treated as if you provided multiple components.
 *
 * @param first the first and only required component.
 * @param more additional components, which will be joined to the first.
 */
expect fun Path(first: String, vararg more: String): Path

