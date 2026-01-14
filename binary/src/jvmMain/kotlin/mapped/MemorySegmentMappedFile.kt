package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.io.JvmPath
import garden.ephemeral.hex.binary.io.Path
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption

/**
 * JVM implementation of a mapped file backed by a [MemorySegment].
 *
 * Not a lot of use by itself, but it's most of the logic for [FileChannelMappedFile].
 *
 * It also isn't [AutoCloseable], because instances by themselves only get returned
 * as slices which can't be closed, and because the owning implementation will usually
 * have other things to close as well.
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
            (destinationFile as JvmPath).internalPath,
            StandardOpenOption.READ, StandardOpenOption.WRITE
        ).use { fileChannel ->
            fileChannel.map(FileChannel.MapMode.READ_WRITE, 0L, byteSize(), Arena.ofAuto())
                .copyFrom(mappedSegment)
                .force()
        }
    }
}