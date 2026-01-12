package garden.ephemeral.hex.viewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Holds the state around the selection of a range inside the hex viewer.
 *
 * Can be in one of three states:
 * - nothing selected
 * - just an anchor selected (one offset)
 * - an anchor and lead are selected (a range of offsets)
 */
interface HexViewerSelectionState {

    /**
     * Tracks the current anchor selection offset. Is typically selected first.
     *
     * Will be negative if the lead is not set.
     */
    var anchorOffset: Long

    /**
     * Tracks the current lead selection offset.
     *
     * Will be negative if the lead is not set.
     */
    var leadOffset: Long

    /**
     * Tests whether anything is selected.
     *
     * @return `true` if anything is selected, `false` otherwise.
     */
    fun isAnythingSelected() = anchorOffset >= 0

    /**
     * Tests whether an offset is in the current selection.
     *
     * @param offset the offset to test.
     * @return `true` if that offset is in the current selection, `false` otherwise.
     */
    fun isOffsetSelected(offset: Long) = when {
        anchorOffset < 1 -> false
        leadOffset < 1 -> offset == anchorOffset
        anchorOffset < leadOffset -> offset in anchorOffset..leadOffset
        else /* anchorOffset >= leadOffset */ -> offset in leadOffset..anchorOffset
    }

    /**
     * Gets the range of selected offsets.
     *
     * @return the range.
     */
    fun selectedOffsets(): LongRange = when {
        anchorOffset < 0 -> LongRange.EMPTY
        leadOffset < 1 -> anchorOffset..anchorOffset
        anchorOffset < leadOffset -> anchorOffset..leadOffset
        else /* leadOffset >= anchorOffset */ -> leadOffset..anchorOffset
    }

    /**
     * Begins a new selection.
     *
     * @param anchor the anchor selection offset.
     */
    fun beginSelection(anchor: Long) {
        anchorOffset = anchor
    }

    /**
     * Extends the selection, if present.
     *
     * @param lead the new lead selection offset.
     */
    fun extendSelection(lead: Long) {
        if (anchorOffset >= 0) {
            leadOffset = lead
        }
    }

    /**
     * Tracks the current drag status.
     */
    var isDragging: Boolean

    /**
     * Begins a new selection and records that dragging has started.
     *
     * @param anchor the anchor selection offset.
     */
    fun beginDraggedSelection(anchor: Long) {
        beginSelection(anchor = anchor)
        isDragging = true
    }

    /**
     * Extends the selection, if present and dragging.
     *
     * @param lead the new lead selection offset.
     */
    fun extendDraggedSelection(lead: Long) {
        if (isDragging) {
            extendSelection(lead = lead)
        }
    }

    /**
     * Cancels the drag-to-select behavior, keeping the selection itself intact.
     */
    fun cancelDraggedSelection() {
        isDragging = false
    }

    /**
     * Clears the selection.
     */
    fun selectNone() {
        leadOffset = 0
        anchorOffset = 0
    }
}

private class HexViewerSelectionStateImpl : HexViewerSelectionState {
    override var anchorOffset: Long by mutableLongStateOf(-1)
    override var leadOffset: Long by mutableLongStateOf(-1)
    override var isDragging: Boolean by mutableStateOf(false)
}

/**
 * Creates an instance of [HexViewerSelectionState] backed by Compose mutable state.
 *
 * @return the hex viewer selection state.
 */
fun createHexViewerSelectionState(): HexViewerSelectionState = HexViewerSelectionStateImpl()
