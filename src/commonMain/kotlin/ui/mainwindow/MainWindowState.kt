package garden.ephemeral.hex.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import garden.ephemeral.hex.io.IOException
import garden.ephemeral.hex.io.Path
import garden.ephemeral.hex.io.chunked.Chunk
import garden.ephemeral.hex.io.chunked.ChunkCache
import garden.ephemeral.hex.io.chunked.ChunkExtent
import garden.ephemeral.hex.io.chunked.ChunkLoader
import garden.ephemeral.hex.io.mapped.CloseableMappedFile
import garden.ephemeral.hex.io.mapped.MappableFileSystem
import garden.ephemeral.hex.io.mapped.MappedFile
import garden.ephemeral.hex.ui.datatransfer.createNativeClipEntryForBinarySelection
import garden.ephemeral.hex.util.ImmutableByteArray
import garden.ephemeral.hex.util.newDependent
import garden.ephemeral.hex.util.requireNonNegative
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * State class holding all the known state about a single window viewing a single file.
 *
 * @property filePath the path to the file.
 * @property fileSystem the file system the file is on.
 */
class MainWindowState(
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
    var fileSize by mutableStateOf(0L)
        private set

    /**
     * The size of a single chunk in the file, in bytes.
     *
     * Chunks are used as a means of dividing the file up so that we can support
     * more than [Int.MAX_VALUE] rows in the hex view, but they also turn out to be
     * a convenient size for caching.
     */
    val chunkSize = 8192

    /**
     * The number of chunks in the file. Derived from [fileSize] and [chunkSize].
     */
    var chunkCount by mutableStateOf(0)
        private set

    private var chunkCache by mutableStateOf(ChunkCache(ChunkLoaderImpl()))

    /**
     * Tracks the current selection.
     */
    var selection by mutableStateOf<Selection?>(null)

    /**
     * Tracks the current drag status.
     */
    var isDragging by mutableStateOf(false)

    /**
     * Position of the dropdown menu, or `null` if it is not visible.
     */
    private var dropdownMenuOffset by mutableStateOf<DpOffset?>(null)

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

    /**
     * Gets a chunk from the cache.
     * If it is in the cache already, its data is returned.
     * If it isn't in the cache, the provided coroutine scope is used to launch
     * a new coroutine to preload the chunk so it will be ready by a later call.
     *
     * @param chunkIndex the index of the chunk to get.
     * @param coroutineScope a coroutine scope used to launch background tasks.
     */
    fun getChunk(chunkIndex: Int, coroutineScope: CoroutineScope): Chunk {
        return chunkCache.getChunk(chunkIndex, coroutineScope)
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

        val temp = ((fileSize + chunkSize - 1) / chunkSize)
        if (temp > Int.MAX_VALUE) {
            throw UnsupportedOperationException("Chunk count for file size $fileSize exceeds the maximum size we can support. If this happens, you're dealing with truly gigantic files, and might have to try and solve the real problem of making LazyColumn support Long indices and sizes.")
        }
        chunkCount = temp.toInt()

        chunkCache = ChunkCache(ChunkLoaderImpl())
    }

    /**
     * Begins a new selection and records that dragging has started.
     *
     * @param anchor the anchor selection index.
     */
    fun beginDraggedSelection(anchor: Long) {
        beginSelection(anchor = anchor)
        isDragging = true
    }

    /**
     * Begins a new selection.
     *
     * @param anchor the anchor selection index.
     */
    fun beginSelection(anchor: Long) {
        selection = Selection(anchor = anchor)
    }

    /**
     * Extends the selection, if present and dragging.
     *
     * @param lead the new lead selection index.
     */
    fun extendDraggedSelection(lead: Long) {
        if (isDragging) {
            extendSelection(lead = lead)
        }
    }

    /**
     * Extends the selection, if present.
     *
     * @param lead the new lead selection index.
     */
    fun extendSelection(lead: Long) {
        selection?.let { selection = it.copy(lead = lead) }
    }

    /**
     * Cancels the drag-to-select behaviour, keeping the selection itself intact.
     */
    fun cancelDraggedSelection() {
        isDragging = false
    }

    /**
     * Selects a range over the entire file.
     */
    fun selectAll() {
        if (fileSize > 0) {
            selection = Selection(anchor = 0L, lead = fileSize - 1)
        }
    }

    /**
     * Tests whether an index is in the current selection.
     *
     * @param index the index to test.
     * @return `true` if that index is in the current selection, `false` otherwise.
     */
    fun isIndexSelected(index: Long) = selection?.contains(index) ?: false

    /**
     * Tests whether anything is selected.
     *
     * @return `true` if anything is selected, `false` otherwise.
     */
    fun isAnythingSelected() = selection != null

    /**
     * Launches a background task to copy the specified range of bytes from the binary to the clipboard.
     *
     * @param coroutineScope a coroutine scope for running background tasks.
     * @param clipboard the clipboard.
     */
    fun copySelectedBytesToClipboard(coroutineScope: CoroutineScope, clipboard: Clipboard) {
        coroutineScope.launch {
            selection?.let { selection ->
                val transferable = createNativeClipEntryForBinarySelection(
                    state = this@MainWindowState,
                    range = selection.toRange(),
                )
                clipboard.setClipEntry(ClipEntry(nativeClipEntry = transferable))
            }
        }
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

    /**
     * Shows the dropdown menu.
     *
     * @param offset the offset to display it at.
     * @param density the display density.
     */
    fun showDropdownMenu(offset: Offset, density: Density) {
        dropdownMenuOffset = with(density) {
            DpOffset(x = offset.x.toDp(), y = offset.y.toDp())
        }
    }

    /**
     * Hides the dropdown menu.
     */
    fun hideDropdownMenu() {
        dropdownMenuOffset = null
    }

    /**
     * Tests whether the dropdown menu is visible.
     * Receives the offset to the menu if it is.
     *
     * @param block a block to run, taking the dropdown menu offset.
     */
    @Composable
    fun ifDropdownMenuVisible(block: @Composable (DpOffset) -> Unit) {
        dropdownMenuOffset?.let { offset ->
            block(offset)
        }
    }

    private inner class ChunkLoaderImpl : ChunkLoader {
        override fun getChunkCount(): Int {
            return chunkCount
        }

        override fun getChunkExtent(chunkIndex: Int): ChunkExtent {
            requireNonNegative(chunkIndex, "chunkIndex")
            val chunkOffset = chunkIndex.toLong() * chunkSize
            val chunkSize = if (chunkIndex < chunkCount - 1) {
                chunkSize
            } else {
                chunkSize.coerceAtMost((fileSize - chunkOffset).toInt())
            }
            return ChunkExtent(offset = chunkOffset, size = chunkSize)
        }

        override suspend fun readChunk(chunkExtent: ChunkExtent): ImmutableByteArray {
            val mappedFile = ensureOpened().mappedFile
            return mappedFile
                .slice(offset = chunkExtent.offset, byteSize = chunkExtent.size.toLong())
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

    /**
     * Holds data about the selection.
     *
     * @property anchor the anchor selection offset. Was typically selected first.
     * @property lead the lead selection offset.
     */
    data class Selection(val anchor: Long, val lead: Long = anchor) {

        /**
         * Converts to a range.
         *
         * @return the range.
         */
        fun toRange(): LongRange = if (anchor <= lead) anchor..lead else lead..anchor

        /**
         * Tests whether the selection contains a given offset.
         *
         * @param offset the offset to test.
         * @return `true` iff the selection contains the given offset.
         */
        operator fun contains(offset: Long): Boolean = toRange().contains(offset)
    }

}