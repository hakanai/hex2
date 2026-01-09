package garden.ephemeral.hex.viewer

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * A state object that can be hoisted to control and observe scrolling of a [HexViewer].
 *
 * You can create one using [rememberHexViewerScrollState].
 * Orientation is currently always vertical.
 *
 * @param initialOffset the initial scroll offset.
 */
class HexViewerScrollState(initialOffset: Long = 0L): ScrollableState {

    /**
     * The scroll offset, in pixels.
     */
    var offset by mutableLongStateOf(initialOffset)
        private set

    /**
     * Fractional offset kept as a separate value so that we can dodge precision issues.
     */
    private var fractionalOffset by mutableFloatStateOf(0.0f)

    /**
     * The maximum scroll offset, in pixels.
     */
    var maxOffset by mutableLongStateOf(0L)
        private set

    /**
     * The size of the visible part of the text field, in the direction of scrolling, in pixels.
     */
    var viewportSize by mutableIntStateOf(0)
         private set

    /**
     * Called when the layout changes the size of the scrollable area.
     *
     * @param hexViewerSize the height the viewer wants to be.
     * @param viewportSize the height available in the scrollable viewport.
     */
    internal fun onLayoutUpdated(hexViewerSize: Long, viewportSize: Int) {
        this.maxOffset = (hexViewerSize - viewportSize).coerceAtLeast(0L)
        this.viewportSize = viewportSize
    }

    private val scrollableState = ScrollableState { delta ->
        if (viewportSize <= 0) {
            return@ScrollableState 0.0f
        }

        val wholeDelta = delta.toInt()
        val fractionalDelta = delta - wholeDelta
        var newOffset = offset + wholeDelta
        var newFractionalOffset = fractionalOffset + fractionalDelta

        // maintaining condition 0 <= fraction < 1
        if (newFractionalOffset >= 1.0f) {
            newOffset++
            newFractionalOffset -= 1.0f
        } else if (newFractionalOffset < 0.0f) {
            newOffset--
            newFractionalOffset += 1.0f
        }

        if (newOffset > maxOffset) {
            // case where delta > 0 and offset would have gone > maxOffset
            offset = maxOffset
            fractionalOffset = 0.0f
            (newOffset - maxOffset).toFloat() - fractionalOffset
        } else if (newOffset < 0L) {
            // case where delta < 0 and offset would have gone < 0
            offset = 0L
            fractionalOffset = 0.0f
            newOffset.toFloat() - fractionalOffset
        } else {
            // in all other cases, the entire delta was consumed
            offset = newOffset
            fractionalOffset = newFractionalOffset
            delta
        }
    }

    override suspend fun scroll(
        scrollPriority: MutatePriority,
        block: suspend ScrollScope.() -> Unit
    ): Unit = scrollableState.scroll(scrollPriority, block)

    override fun dispatchRawDelta(delta: Float): Float =
        scrollableState.dispatchRawDelta(delta)

    override val isScrollInProgress: Boolean
        get() = scrollableState.isScrollInProgress

    companion object {
        internal val Saver = listSaver<HexViewerScrollState, Any>(
            save = { listOf(it.offset) },
            restore = { restored ->
                HexViewerScrollState(
                    initialOffset = restored[0] as Long
                )
            },
        )
    }
}

@Composable
fun rememberHexViewerScrollState(initialOffset: Long = 0L): HexViewerScrollState = rememberSaveable(saver = HexViewerScrollState.Saver) {
    HexViewerScrollState(initialOffset)
}
