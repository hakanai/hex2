package garden.ephemeral.hex.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import garden.ephemeral.hex.io.IOException
import garden.ephemeral.hex.io.Path
import garden.ephemeral.hex.io.chunked.Chunk
import garden.ephemeral.hex.io.chunked.ChunkCache
import garden.ephemeral.hex.io.chunked.ChunkExtent
import garden.ephemeral.hex.io.chunked.ChunkLoader
import garden.ephemeral.hex.io.mapped.CloseableMappedFile
import garden.ephemeral.hex.io.mapped.MappableFileSystem
import garden.ephemeral.hex.io.mapped.MappedFile
import garden.ephemeral.hex.util.ImmutableByteArray
import garden.ephemeral.hex.util.newDependent
import garden.ephemeral.hex.util.requireNonNegative
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * State class holding the state of the binary file in the viewer.
 *
 * @property filePath the path to the file.
 * @property fileSystem the file system the file is on.
 */
class BinaryFileState(
    val filePath: Path,
    val fileSystem: MappableFileSystem,
) : AutoCloseable {
    /**
     * The current state of the file handle.
     */
    var openState by mutableStateOf(Closed as OpenState)
        private set

    private val openStateLock = Any()

    /**
     * The size of the file.
     *
     * At the time of writing, this is updated every time the file is reopened.
     * Really, we should be checking it more frequently and reacting to it changing.
     * We would also like to invalidate any cached chunks where the data was modified on disk,
     * but how do we determine that?
     * The file being mutated by someone else is a hard problem in general.
     */
    var fileSize by mutableLongStateOf(0L)
        private set

    /**
     * The size of a single chunk in the file, in bytes.
     *
     * We used to use this to divide the file up so that we could support more than
     * [Int.MAX_VALUE] rows in the view, but it turns out using lazy lists was not
     * performant. Converting to a single hand-painted canvas with its own virtual
     * scrolling was not only much faster, but removed the Int limitation.
     *
     * However, chunking the file is still a good idea for performance reasons.
     */
    val chunkSize = 8192L

    /**
     * The number of chunks in the file. Derived from [fileSize] and [chunkSize].
     */
    var chunkCount by mutableLongStateOf(0L)
        private set

    private var chunkCache by mutableStateOf(ChunkCache(ChunkLoaderImpl()))

    /**
     * Gets a chunk from the cache.
     * If it is in the cache already, its data is returned.
     * If it isn't in the cache, the provided coroutine scope is used to launch
     * a new coroutine to preload the chunk so it will be ready by a later call.
     *
     * @param chunkIndex the index of the chunk to get.
     * @param coroutineScope a coroutine scope used to launch background tasks.
     */
    fun getChunk(chunkIndex: Long, coroutineScope: CoroutineScope): Chunk {
        return chunkCache.getChunk(chunkIndex, coroutineScope)
    }

    /**
     * Uses the provided coroutine scope to launch a new coroutine to open the file.
     *
     * @param coroutineScope a coroutine scope used to launch background tasks.
     */
    fun open(coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            ensureOpened()
        }
    }

    private suspend fun ensureOpened(): Opened {
        //TODO: Hopefully double-checked locking is safe to use with mutable states!
        //      This is the only access to `openState` outside of a `openStateLock` guard.
        (openState as? Opened)?.let { return it }
        while (true) {
            (openState as? Opened)?.let { return it }

            openState = Opening

            try {
                openState = fileSystem.mapReadOnly(filePath)
                    .newDependent { newMappedFile ->
                        Opened(closeableMappedFile = newMappedFile).also {
                            onFileSizeChanged(newMappedFile.byteSize())
                        }
                    }
            } catch (e: IOException) {
                openState = OpenFailed(error = e)
            }

            // TODO: This should have some kind of exponential backoff,
            //       and the user should be aware of the remaining time.
            delay(10.seconds)
        }
    }

    private fun onFileSizeChanged(newFileSize: Long) {
        fileSize = newFileSize
        chunkCount = (fileSize + chunkSize - 1) / chunkSize
        chunkCache = ChunkCache(ChunkLoaderImpl())
    }

    override fun close() {
        synchronized(openStateLock) {
            val openedState = openState as? Opened
            if (openedState != null) {
                openedState.close()
                openState = Closed
            }
        }
    }

    private inner class ChunkLoaderImpl : ChunkLoader {
        override fun getChunkCount(): Long {
            return chunkCount
        }

        override fun getChunkExtent(chunkIndex: Long): ChunkExtent {
            requireNonNegative(chunkIndex, "chunkIndex")
            val chunkOffset = chunkIndex * chunkSize
            val chunkSize = if (chunkIndex < chunkCount - 1) {
                chunkSize
            } else {
                chunkSize.coerceAtMost(fileSize - chunkOffset)
            }
            return ChunkExtent(offset = chunkOffset, size = chunkSize)
        }

        override suspend fun readChunk(chunkExtent: ChunkExtent): ImmutableByteArray {
            val mappedFile = ensureOpened().mappedFile
            return mappedFile
                .slice(offset = chunkExtent.offset, byteSize = chunkExtent.size)
                .copyToImmutableByteArray()
        }
    }

    /**
     * Possible states for the mapped file.
     */
    sealed interface OpenState

    /**
     * The file handle has been closed, or has not yet been opened.
     */
    data object Closed : OpenState

    /**
     * The file handle is currently being opened.
     */
    data object Opening : OpenState

    /**
     * The file is open.
     */
    data class Opened(private val closeableMappedFile: CloseableMappedFile) : OpenState,
        AutoCloseable by closeableMappedFile {

        /**
         * Access to the file content.
         */
        val mappedFile: MappedFile by this::closeableMappedFile
    }

    /**
     * An error occurred trying to open the file handle.
     * In such a situation, the system should try to open it again real soon.
     *
     * @property error the error which occurred.
     */
    data class OpenFailed(val error: Exception) : OpenState

}
