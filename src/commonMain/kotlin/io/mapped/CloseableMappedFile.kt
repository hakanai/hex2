package garden.ephemeral.hex.io.mapped

/**
 * A simplified interface to a memory-mapped file, plus the ability to close it.
 */
interface CloseableMappedFile : MappedFile, AutoCloseable
