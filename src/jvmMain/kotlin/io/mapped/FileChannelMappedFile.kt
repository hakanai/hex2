package garden.ephemeral.hex.io.mapped

import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.nio.channels.FileChannel

internal class JvmFileChannelMappedFile private constructor(
    private val fileChannel: FileChannel,
    private val memoryArena: Arena = Arena.ofShared(),
    private val mappedSegment: MemorySegment = fileChannel.map(
        FileChannel.MapMode.READ_ONLY, 0L, fileChannel.size(),
        memoryArena
    )
) : MappedFile by JvmMemorySegmentMappedFile(mappedSegment), CloseableMappedFile {

    override fun close() =
        try {
            memoryArena.close()
        } finally {
            fileChannel.close()
        }
}
