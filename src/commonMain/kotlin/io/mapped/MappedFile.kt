package garden.ephemeral.hex.io.mapped

import garden.ephemeral.hex.io.Path
import garden.ephemeral.hex.util.ImmutableByteArray
import java.nio.ByteBuffer

/**
 * A simplified interface to a memory-mapped file.
 *
 * This interface omits `AutoCloseable` so that calling code can't call it.
 */
interface MappedFile {
    fun byteSize(): Long

    fun copyToImmutableByteArray(fileOffset: Long, byteCount: Int) =
        copyToNewByteArray(fileOffset, byteCount).run(::ImmutableByteArray)

    fun copyToNewByteArray(fileOffset: Long, byteCount: Int) =
        ByteArray(byteCount).also { copyToByteArray(fileOffset, it) }

    fun copyToByteArray(
        fileOffset: Long,
        array: ByteArray,
        arrayOffset: Int = 0,
        byteCount: Int = array.size,
    )

    fun copyToByteBuffer(fileOffset: Long, buffer: ByteBuffer)

    fun copyToFile(fileOffset: Long, byteCount: Long, destinationFile: Path) {
        MappableFileSystem.SYSTEM.mapReadOnly(destinationFile).use { mappedFile ->
            copyToMappedFile(fileOffset, byteCount, mappedFile)
        }
    }

    fun copyToMappedFile(fileOffset: Long, byteCount: Long, destination: MappedFile)
}