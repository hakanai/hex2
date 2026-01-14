package garden.ephemeral.hex.binary

import garden.ephemeral.hex.binary.io.IOException
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.mapped.MappedFileSystems
import garden.ephemeral.hex.binary.mapped.MemoryMappedFileBinary
import garden.ephemeral.hex.binary.util.newDependent

/**
 * Factory for creating binary implementations for common things.
 */
object BinaryFactory {
    /**
     * Wraps a byte array, returning it as a binary.
     * 
     * @param array the byte array.
     * @return the binary.
     */
    fun wrap(array: ByteArray): Binary {
        return ByteArrayBinary(array)
    }

    /**
     * Opens a file, returning it as a binary.
     *
     * @param file the file.
     * @return the binary.
     * @throws IOException if the file could not be opened for reading.
     */
    @Throws(IOException::class)
    fun openFileAsBinary(file: Path): Binary = MappedFileSystems.System.mapReadOnly(file)
        .newDependent { MemoryMappedFileBinary(it) }
}
