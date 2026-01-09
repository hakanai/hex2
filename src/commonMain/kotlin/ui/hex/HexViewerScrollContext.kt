package garden.ephemeral.hex.ui.hex

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset

/**
 * A collection of precomputed values which depend on both the scroll state and the metrics.
 */
class HexViewerScrollContext(
    private val metrics: HexViewerMetrics,
    val visibleFirstRow: Long,
    val pixelOffset: Int,
    val visibleRowCount: Int,
    val firstRowY: Int,
) {

    /**
     * Looks up a file offset by an offset in the view.
     *
     * Correctly distinguishes the hex column and the ASCII column.
     *
     * @param offset the view offset.
     * @return the file offset.
     */
    fun getFileOffsetAtViewOffset(offset: Offset): Long {
        val x = offset.x.toInt()
        val y = offset.y.toInt()

        val columnMetrics =
            if (x < metrics.hexColumn.endWithPadding) metrics.hexColumn else metrics.asciiColumn
        val columnIndex = ((x - columnMetrics.start) / columnMetrics.cellWidth)
            .coerceIn(0..<HexViewerDefaults.BytesPerRow)
        val viewRowIndex = ((y - firstRowY) / metrics.rowHeight)
            .coerceIn(0..<visibleRowCount)
        val modelRowIndex = viewRowIndex + visibleFirstRow

        return getFileOffsetAtModelRowColumn(modelRowIndex, columnIndex)
    }

    private fun getFileOffsetAtModelRowColumn(modelRowIndex: Long, modelColumnIndex: Int): Long =
        (modelRowIndex * HexViewerDefaults.BytesPerRow + modelColumnIndex)
            .coerceIn(0L..<metrics.fileSize)

}

@Composable
fun rememberHexViewerScrollContext(
    metrics: HexViewerMetrics,
    scrollState: HexViewerScrollState,
): HexViewerScrollContext = remember(metrics, scrollState.viewportSize, scrollState.offset) {
    val visibleFirstRow: Long = scrollState.offset / metrics.rowHeight
    val pixelOffset: Int = (scrollState.offset % metrics.rowHeight).toInt()
    val visibleRowCount: Int = (scrollState.viewportSize / metrics.rowHeight) + 1
    val firstRowY: Int = metrics.headerHeight - pixelOffset
    HexViewerScrollContext(
        metrics = metrics,
        visibleFirstRow = visibleFirstRow,
        pixelOffset = pixelOffset,
        visibleRowCount = visibleRowCount,
        firstRowY = firstRowY,
    )
}
