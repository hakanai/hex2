package garden.ephemeral.hex.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import garden.ephemeral.hex.binary.io.IOException
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.mapped.CloseableMappedFile
import garden.ephemeral.hex.binary.mapped.MappedFile
import garden.ephemeral.hex.binary.mapped.MappedFileSystem
import garden.ephemeral.hex.binary.util.ImmutableByteArray
import garden.ephemeral.hex.binary.util.newDependent
import garden.ephemeral.hex.binary.util.requireNonNegative
import garden.ephemeral.hex.io.chunked.Chunk
import garden.ephemeral.hex.io.chunked.ChunkCache
import garden.ephemeral.hex.io.chunked.ChunkLoader
import garden.ephemeral.hex.viewer.BinaryFileState.Closed
import garden.ephemeral.hex.viewer.BinaryFileState.OpenFailed
import garden.ephemeral.hex.viewer.BinaryFileState.OpenState
import garden.ephemeral.hex.viewer.BinaryFileState.Opened
import garden.ephemeral.hex.viewer.BinaryFileState.Opening
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * Holds the state around the currently-viewed file.
 */
interface BinaryFileState : AutoCloseable {
    /**
     * The path to the file.
     */
    val filePath: Path

    /**
     * The file system the file is on.
     */
    val fileSystem: MappedFileSystem

    /**
     * The current state of the file handle.
     */
    val openState: OpenState

    /**
     * The size of the file.
     *
     * At the time of writing, this is updated every time the file is reopened.
     * Really, we should be checking it more frequently and reacting to it changing.
     * We would also like to invalidate any cached chunks where the data was modified on disk,
     * but how do we determine that?
     * The file being mutated by someone else is a hard problem in general.
     */
    val fileSize: Long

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
    val chunkSize: Long

    /**
     * The number of chunks in the file. Derived from [fileSize] and [chunkSize].
     */
    val chunkCount: Long

    /**
     * Uses the provided coroutine scope to launch a new coroutine to open the file.
     *
     * @param coroutineScope a coroutine scope used to launch background tasks.
     */
    fun open(coroutineScope: CoroutineScope)

    /**
     * Gets a chunk from the cache.
     * If it is in the cache already, its data is returned.
     * If it isn't in the cache, the provided coroutine scope is used to launch
     * a new coroutine to preload the chunk so it will be ready by a later call.
     *
     * @param chunkIndex the index of the chunk to get.
     * @param coroutineScope a coroutine scope used to launch background tasks.
     */
    fun getChunk(chunkIndex: Long, coroutineScope: CoroutineScope): Chunk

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

private class BinaryFileStateImpl(
    override val filePath: Path,
    override val fileSystem: MappedFileSystem,
) : BinaryFileState, ChunkLoader {
    override var openState by mutableStateOf<OpenState>(Closed)
        private set

    private val openStateLock = Any()

    override var fileSize by mutableLongStateOf(0)
        private set

    override val chunkSize: Long = 8 * 1024

    override var chunkCount by mutableLongStateOf(0)
        private set

    private var chunkCache = ChunkCache(chunkLoader = this)

    private fun onFileSizeChanged(newFileSize: Long) {
        fileSize = newFileSize
        chunkCount = (fileSize + chunkSize - 1) / chunkSize

        // XXX: Ideally, we would also like this to trigger when the file is modified in any way,
        // but getting that information reliably is not easy.
        chunkCache.invalidateAll()
    }

    override fun getChunk(chunkIndex: Long, coroutineScope: CoroutineScope): Chunk {
        return chunkCache.getChunk(chunkIndex, coroutineScope)
    }

    private suspend fun ensureOpened(): Opened {
        //TODO: Hopefully double-checked locking is safe to use with mutable states!
        //      This is the only access to `openState` outside of a `openStateLock` guard.
        (openState as? Opened)?.let { return it }
        while (true) {
            synchronized(openStateLock) {
                (openState as? Opened)?.let { return it }

                openState = Opening

                openState = try {
                    fileSystem.mapReadOnly(filePath)
                        .newDependent { newMappedFile ->
                            Opened(closeableMappedFile = newMappedFile).also {
                                onFileSizeChanged(newMappedFile.byteSize())
                            }
                        }
                } catch (e: IOException) {
                    OpenFailed(error = e)
                }
            }

            // TODO: This should have some kind of exponential backoff,
            //       and the user should be aware of the remaining time.
            delay(10.seconds)
        }
    }

    override fun open(coroutineScope: CoroutineScope) {
        coroutineScope.launch {
            ensureOpened()
        }
    }

    override suspend fun readChunk(chunkIndex: Long): ImmutableByteArray {
        requireNonNegative(chunkIndex, "chunkIndex")

        val offset = chunkIndex * chunkSize
        val byteSize = if (chunkIndex < chunkCount - 1) {
            chunkSize
        } else {
            chunkSize.coerceAtMost(fileSize - offset)
        }

        val mappedFile = ensureOpened().mappedFile
        return mappedFile
            .slice(offset = offset, byteSize = byteSize)
            .copyToImmutableByteArray()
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
}

/**
 * Creates an instance of [BinaryFileState] backed by Compose mutable state.
 *
 * @param filePath the path to the file.
 * @param fileSystem the file system the file is on.
 * @return the hex viewer file state.
 */
fun createHexViewerFileState(filePath: Path, fileSystem: MappedFileSystem): BinaryFileState =
    BinaryFileStateImpl(filePath, fileSystem)
