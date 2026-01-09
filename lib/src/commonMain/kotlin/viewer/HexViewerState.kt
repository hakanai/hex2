package garden.ephemeral.hex.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import garden.ephemeral.hex.ui.datatransfer.createNativeClipEntryForBinarySelection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * State class holding the state of the hex viewer.
 *
 * @property binaryFileState the state of the binary file.
 */
class HexViewerState(
    val binaryFileState: BinaryFileState,
) : AutoCloseable by binaryFileState {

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
        val fileSize = binaryFileState.fileSize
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
                    state = this@HexViewerState.binaryFileState,
                    range = selection.toRange(),
                )
                clipboard.setClipEntry(ClipEntry(nativeClipEntry = transferable))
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
