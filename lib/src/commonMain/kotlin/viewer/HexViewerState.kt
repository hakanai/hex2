package garden.ephemeral.hex.viewer

import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.mapped.MappedFileSystem
import garden.ephemeral.hex.ui.datatransfer.createNativeClipEntryForBinarySelection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Holds the state for the hex viewer.
 */
interface HexViewerState : BinaryFileState, HexViewerSelectionState {

    /**
     * Selects a range over the entire file.
     */
    fun selectAll()

    /**
     * Launches a background task to copy the specified range of bytes from the binary to the clipboard.
     *
     * @param coroutineScope a coroutine scope for running background tasks.
     * @param clipboard the clipboard.
     */
    fun copySelectedBytesToClipboard(coroutineScope: CoroutineScope, clipboard: Clipboard)
}

class HexViewerStateImpl(
    val fileState: BinaryFileState,
    val selectionState: HexViewerSelectionState = createHexViewerSelectionState(),
) : HexViewerState,
    BinaryFileState by fileState,
    HexViewerSelectionState by selectionState {

    // Some awkward methods which needed a combination of binary and selection state.

    override fun selectAll() {
        if (fileSize > 0) {
            // Following the convention I see in text editors.
            beginSelection(anchor = fileSize - 1)
            extendSelection(lead = 0L)
        }
    }

    override fun copySelectedBytesToClipboard(coroutineScope: CoroutineScope, clipboard: Clipboard) {
        val selectedOffsets = selectedOffsets()
        if (selectedOffsets.isEmpty()) return
        coroutineScope.launch {
            val transferable = createNativeClipEntryForBinarySelection(
                state = fileState,
                range = selectedOffsets,
            )
            clipboard.setClipEntry(ClipEntry(nativeClipEntry = transferable))
        }
    }

}

/**
 * Creates an instance of [HexViewerState] backed by Compose mutable state.
 *
 * @param filePath the path to the file.
 * @param fileSystem the file system the file is on.
 * @return the hex viewer file state.
 */
fun createHexViewerState(filePath: Path, fileSystem: MappedFileSystem): HexViewerState =
    HexViewerStateImpl(
        fileState = createHexViewerFileState(filePath = filePath, fileSystem = fileSystem),
        selectionState = createHexViewerSelectionState(),
    )
