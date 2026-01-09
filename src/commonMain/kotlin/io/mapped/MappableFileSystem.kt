package garden.ephemeral.hex.io

expect fun createPlatformMappedFileSystem(): MappableFileSystem

/**
 * A simplified interface to a file system where files can be opened by mapping them into memory.
 *
 * Implementations need not actually map the files into memory, but should use the method
 * giving them the best performance available on the respective platform.
 */
interface MappableFileSystem {
    fun mapReadOnly(path: Path): CloseableMappedFile

    companion object {
        val SYSTEM = createPlatformMappedFileSystem()
    }
}
