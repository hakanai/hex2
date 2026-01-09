package garden.ephemeral.hex.io.mapped

import garden.ephemeral.hex.io.Path

expect fun createPlatformMappedFileSystem(): MappableFileSystem

/**
 * A simplified interface to a file system where files can be opened by mapping them into memory.
 *
 * Implementations need not actually map the files into memory, but should use the method
 * giving them the best performance available on the respective platform.
 */
interface MappableFileSystem {

    /**
     * Maps a file read-only.
     *
     * @param path the path to the file.
     * @return the mapped file. The caller should close it at some point in the future.
     */
    fun mapReadOnly(path: Path): CloseableMappedFile

    companion object {
        val SYSTEM = createPlatformMappedFileSystem()
    }
}
