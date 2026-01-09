package garden.ephemeral.hex.io.mapped

import garden.ephemeral.hex.io.Path
import garden.ephemeral.hex.util.newDependent
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

/**
 * JVM implementation of a mapped file backed by a [MemorySegment].
 */
internal open class MemorySegmentMappedFile(private val mappedSegment: MemorySegment) : MappedFile {
    override fun byteSize() = mappedSegment.byteSize()

    override fun slice(offset: Long, byteSize: Long): MappedFile =
        MemorySegmentMappedFile(mappedSegment = mappedSegment.asSlice(offset, byteSize))

    override fun copyToByteArray(array: ByteArray, arrayOffset: Int) {
        MemorySegment.ofArray(array).asSlice(arrayOffset.toLong()).copyFrom(mappedSegment)
    }

    override fun copyToByteBuffer(buffer: ByteBuffer) {
        MemorySegment.ofBuffer(buffer).copyFrom(mappedSegment)
    }

    override fun copyToFile(destinationFile: Path) {
        FileChannel.open(
            destinationFile.internalPath,
            StandardOpenOption.READ, StandardOpenOption.WRITE
        ).use { fileChannel ->
            fileChannel.map(FileChannel.MapMode.READ_WRITE, 0L, byteSize(), Arena.ofAuto())
                .copyFrom(mappedSegment)
                .force()
        }
    }
}
