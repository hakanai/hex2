package garden.ephemeral.hex.binary.mapped

import garden.ephemeral.hex.binary.util.closingInOrder
import garden.ephemeral.hex.binary.util.newDependent
import java.lang.AutoCloseable
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.nio.channels.FileChannel

/**
 * JVM implementation of a mapped file backed by a [java.nio.channels.FileChannel].
 */
internal class FileChannelMappedFile private constructor(
    private val fileChannel: FileChannel,
    private val memoryArena: Arena,
    private val mappedSegment: MemorySegment,
) : MemorySegmentMappedFile(mappedSegment),
    AutoCloseable by closingInOrder(memoryArena, fileChannel),
    CloseableMappedFile {

    companion object {
        /**
         * Factory method standing in as the constructor, so you only need to pass in the channel.
         *
         * @param fileChannel the file channel.
         * @return the mapped file.
         */
        operator fun invoke(fileChannel: FileChannel): CloseableMappedFile =
            Arena.ofShared()
                .newDependent { memoryArena ->
                    // We don't _need_ to keep the channel open once we have mapped it, but doing
                    // so indicates that we intend to claim ownership over the file, and may prevent some
                    // awkward situations.
                    val mappedSegment = checkNotNull(
                        fileChannel.map(
                            FileChannel.MapMode.READ_ONLY, 0L, fileChannel.size(),
                            memoryArena
                        )
                    )
                    FileChannelMappedFile(
                        fileChannel = fileChannel,
                        memoryArena = memoryArena,
                        mappedSegment = mappedSegment
                    )
                }
    }
}