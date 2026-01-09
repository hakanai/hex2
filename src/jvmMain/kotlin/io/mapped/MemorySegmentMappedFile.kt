package garden.ephemeral.hex.io.mapped

import java.lang.foreign.MemorySegment
import java.nio.ByteBuffer

/**
 * JVM implementation of a mapped file backed by a [MemorySegment].
 */
internal class MemorySegmentMappedFile(private val mappedSegment: MemorySegment) : MappedFile {
    override fun byteSize() = mappedSegment.byteSize()

    override fun slice(offset: Long, byteSize: Long): MappedFile =
        MemorySegmentMappedFile(mappedSegment = mappedSegment.asSlice(offset, byteSize))

    override fun copyToByteArray(array: ByteArray, arrayOffset: Int) {
        MemorySegment.ofArray(array).asSlice(arrayOffset.toLong()).copyFrom(mappedSegment)
    }

    override fun copyToByteBuffer(buffer: ByteBuffer) {
        MemorySegment.ofBuffer(buffer).copyFrom(mappedSegment)
    }

    override fun copyToMappedFile(destination: MappedFile) {
        require (destination is HasMemorySegment) { "Can't copy to: $destination" }
        destination.mappedSegment.copyFrom(mappedSegment)
    }
}
