package garden.ephemeral.hex.io.chunked

import garden.ephemeral.hex.binary.util.ImmutableByteArray

/**
 * Simplified interface for loading chunks and information about chunks.
 *
 * Exists so that [ChunkCache] does not need the entire state object just to read chunks.
 */
interface ChunkLoader {
    /**
     * A count of the chunks in the file.
     *
     * If the file has not been loaded yet, it will be treated as a zero-size file.
     */
    val chunkCount: Long

    /**
     * Reads a chunk from the file.
     *
     * @param chunkIndex the chunk index to read.
     * @return an immutable byte array containing those bytes.
     */
    suspend fun readChunk(chunkIndex: Long): ImmutableByteArray

}
