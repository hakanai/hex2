package garden.ephemeral.hex.io.chunked

import garden.ephemeral.hex.util.ImmutableByteArray

/**
 * Simplified interface for loading chunks and information about chunks.
 *
 * Exists so that [ChunkCache] does not need the entire state object just to read chunks.
 */
interface ChunkLoader {
    /**
     * Gets a count of the chunks in the file.
     *
     * If the file has not been loaded yet, it will be treated as a zero-size file.
     *
     * @return the chunk count.
     */
    fun getChunkCount(): Long

    /**
     * Determines the extent of a chunk.
     *
     * If the file has not been loaded yet, it will be treated as a zero-size file.
     *
     * @return the chunk extent.
     */
    fun getChunkExtent(chunkIndex: Long): ChunkExtent

    /**
     * Reads a chunk from the file.
     *
     * @param chunkExtent the extent to read.
     * @return a byte string containing those bytes.
     */
    suspend fun readChunk(chunkExtent: ChunkExtent): ImmutableByteArray

}
