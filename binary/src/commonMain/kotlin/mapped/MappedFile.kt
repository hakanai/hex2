package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.util.ImmutableByteArray
import java.nio.ByteBuffer

/**
 * A simplified interface to a memory-mapped file.
 *
 * This interface omits `AutoCloseable` so that calling code can't call it.
 */
interface MappedFile {
    private fun byteSizeAsInt(): Int {
        val size = byteSize()
        require(size <= Int.MAX_VALUE) { "size $size cannot fit in an int!" }
        return size.toInt()
    }

    /**
     * Gets the size of the file.
     *
     * @return the size of the file.
     */
    fun byteSize(): Long

    /**
     * Creates a view of a slice of the file.
     *
     * @param byteRange the range of bytes to include.
     * @return a view of that slice of the file.
     */
    fun slice(byteRange: LongRange) =
        slice(offset = byteRange.first, byteSize = byteRange.last - byteRange.first + 1)

    /**
     * Creates a view of a slice of the file.
     *
     * @param offset the offset.
     * @param byteSize the byte size.
     * @return a view of that slice of the file.
     */
    fun slice(offset: Long, byteSize: Long): MappedFile

    fun copyToImmutableByteArray() =
        copyToNewByteArray().run(::ImmutableByteArray)

    fun copyToNewByteArray() =
        ByteArray(size = byteSizeAsInt()).also(::copyToByteArray)

    fun copyToByteArray(array: ByteArray, arrayOffset: Int = 0)

    fun copyToByteBuffer(buffer: ByteBuffer)

    fun copyToFile(destinationFile: Path)

    // TODO: Decide on a proper API for read-write support.
    // fun copyToMappedFile(destination: MappedFile)
}