package garden.ephemeral.hex.io.chunked

import androidx.compose.runtime.mutableStateMapOf
import garden.ephemeral.hex.binary.util.requireNonNegative
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// TODO: Come up with a reasonable value for this. May even make it configurable.
private const val MAX_CACHED_CHUNKS = 64

/**
 * State object which keeps track of a number of chunks, exposing that as a state,
 * while also tracking which chunks were recently used, and purging the least
 * recently used chunks.
 *
 * @param chunkLoader the slow function to fetch chunks from the file.
 */
class ChunkCache(private val chunkLoader: ChunkLoader) {
    // We need a SnapshotStateMap so that it works properly in Compose.
    // But that doesn't have any way to track the least recently used chunk,
    // so we end up storing two maps and trying to keep their contents in sync.
    private val storage = mutableStateMapOf<Long, Chunk.Loaded>()
    private val lruStorage = object : LinkedHashMap<Long, Long>() {
        override fun removeEldestEntry(eldest: Map.Entry<Long?, Long?>?): Boolean {
            if (eldest != null && size > MAX_CACHED_CHUNKS) {
                storage.remove(eldest.key)
                return true
            } else {
                return false
            }
        }
    }

    /**
     * Gets a chunk from the cache.
     *
     * @param chunkIndex the chunk index to get.
     * @param coroutineScope a coroutine scope which is used to launch a task to preload other chunks
     *        the system thinks might be asked for soon.
     *
     * @return the chunk. If the chunk has not been loaded yet, this will return a [Chunk.Placeholder],
     *         but it should do so fast enough to be used in UI code.
     */
    fun getChunk(chunkIndex: Long, coroutineScope: CoroutineScope): Chunk {
        requireNonNegative(chunkIndex, "chunkIndex")

        val cachedChunk = storage[chunkIndex]

        coroutineScope.launch {
            preload(chunkIndex)

            // Try to have the next chunk in either direction ready before the next call.
            if (chunkIndex > 0) {
                preload(chunkIndex - 1)
            }
            if (chunkIndex < chunkLoader.chunkCount - 1) {
                preload(chunkIndex + 1)
            }
        }

        return cachedChunk ?: Chunk.Placeholder
    }

    private suspend fun preload(chunkIndex: Long) {
        if (!storage.contains(chunkIndex)) {
            storage.getOrPut(chunkIndex) {
                val data = chunkLoader.readChunk(chunkIndex)
                Chunk.Loaded(data = data)
            }
        }

        lruStorage[chunkIndex] = chunkIndex
    }

    /**
     * Invalidates all entries in the cache.
     */
    fun invalidateAll() {
        storage.clear()
        lruStorage.clear()
    }
}