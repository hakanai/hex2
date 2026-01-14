package garden.ephemeral.hex.binary.mapped

/**
 * A simplified interface to a memory-mapped file, plus the ability to close it.
 *
 * After calling [close], calling methods on the [MappedFile] interface will
 * result in undefined behavior.
 */
interface CloseableMappedFile : MappedFile, AutoCloseable
