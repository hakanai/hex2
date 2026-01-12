package garden.ephemeral.hex.viewer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.ContextMenuState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalContextMenuRepresentation
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalLocalization
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.toOffset
import garden.ephemeral.hex.io.chunked.Chunk
import garden.ephemeral.hex.util.ui.detectCombinedTapAndDragGestures
import garden.ephemeral.hex.util.ui.isMenuShortcutKeyPressed
import garden.ephemeral.hex.viewer.generated.resources.Res
import garden.ephemeral.hex.viewer.generated.resources.decoded_text
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
private fun lazyContextMenuItems(state: HexViewerState): () -> List<ContextMenuItem> {
    val localization = LocalLocalization.current
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    return {
        buildList {
            // `ContextMenuItem` has no parameter to disable the menu item, so one assumes that their
            // intended design is to simply remove the actions that you can't perform?
            // But there is also no way to place a separator.
            if (state.isAnythingSelected()) {
                add(ContextMenuItem(label = localization.copy, onClick = {
                    state.copySelectedBytesToClipboard(coroutineScope, clipboard)
                }))
            }
            add(ContextMenuItem(label = localization.selectAll, onClick = {
                state.selectAll()
            }))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HexViewer(
    state: HexViewerState,
    scrollState: HexViewerScrollState = rememberHexViewerScrollState(),
    colors: HexViewerColors = HexViewerDefaults.colors(),
    typography: HexViewerTypography = HexViewerDefaults.typography(colors = colors),
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboard.current
    val textMeasurer = rememberTextMeasurer()
    val coroutineScope = rememberCoroutineScope()
    val decodedTextHeader = stringResource(Res.string.decoded_text)

    val metrics = rememberHexViewerMetrics(
        fileSize = state.fileSize,
        textMeasurer = textMeasurer,
        typography = typography,
    )

    val scrollableState = rememberScrollableState(scrollState::dispatchRawDelta)

    Box(
        modifier = modifier
            .fillMaxSize()
            .scrollable(
                state = scrollableState,
                orientation = Orientation.Vertical,
                reverseDirection = true,
            )
            .onGloballyPositioned { coordinates ->
                scrollState.onLayoutUpdated(
                    hexViewerSize = metrics.totalHeight,
                    viewportSize = coordinates.size.height,
                )
            }
    ) {
        val scrollContext = rememberHexViewerScrollContext(
            metrics = metrics,
            scrollState = scrollState,
        )

        // Derpy Compose API. Having to use `rememberUpdatedState` on something that came from `remember`,
        // because `pointerInput` likes to have references which never change.
        val currentScrollContext by rememberUpdatedState(scrollContext)
        var autoscrollSpeed by remember { mutableFloatStateOf(0.0f) }
        if (autoscrollSpeed != 0.0f) {
            LaunchedEffect(autoscrollSpeed) {
                while (true) {
                    delay(50.milliseconds)
                    scrollState.scrollBy(autoscrollSpeed)
                }
            }
        }

        _root_ide_package_.androidx.compose.foundation.text.contextmenu.provider.LocalTextContextMenuToolbarProvider
        LocalContextMenuRepresentation

        ContextMenuArea(
            items = lazyContextMenuItems(state),
            state = remember { ContextMenuState() }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .background(colors.containerColor)
                    .pointerInput(state) {
                        fun PointerInputChange.toFileOffset(): Long {
                            return currentScrollContext.getFileOffsetAtViewOffset(this.position)
                        }

                        detectCombinedTapAndDragGestures(
                            onDragStart = { state.beginDraggedSelection(anchor = it.toFileOffset()) },
                            onDrag = { change ->
                                state.extendDraggedSelection(lead = change.toFileOffset())

                                // Automatic scrolling when dragging past edge.
                                autoscrollSpeed =
                                    (change.position.y - scrollState.viewportSize).coerceAtLeast(0.0f) +
                                            (change.position.y).coerceAtMost(0.0f)
                            },
                            onDragEnd = { state.cancelDraggedSelection() },
                            onTap = { state.beginSelection(anchor = it.toFileOffset()) },
                            onShiftedTapOrDrag = { state.extendSelection(lead = it.toFileOffset()) },
                        )
                    }
                    .focusable()
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        if (event.key == Key.C && event.isMenuShortcutKeyPressed || event.key == Key.Copy) {
                            state.copySelectedBytesToClipboard(coroutineScope, clipboard)
                            true
                        } else if (event.key == Key.A && event.isMenuShortcutKeyPressed) {
                            state.selectAll()
                            true
                        } else {
                            false
                        }
                    }
            ) {
                fun DrawScope.cell(left: Int, top: Int, width: Int, height: Int, block: DrawScope.() -> Unit) {
                    inset(
                        left = left.toFloat(),
                        top = top.toFloat(),
                        right = size.width - (left + width),
                        bottom = size.height - (top + height),
                    ) {
                        block()
                    }
                }

                fun DrawScope.drawAlignedText(textMeasurer: TextMeasurer, text: String, style: TextStyle, alignment: Alignment) {
                    val textLayoutResult = textMeasurer.measure(text = text, style = style)
                    val alignmentOffset = alignment
                        .align(size = textLayoutResult.size, space = size.toIntSize(), layoutDirection = layoutDirection)
                        .toOffset()
                    translate(left = alignmentOffset.x, top = alignmentOffset.y) {
                        drawText(textLayoutResult = textLayoutResult)
                    }
                }

                run {
                    // Backgrounds for the columns of the table
                    cell(
                        left = metrics.offsetColumn.startWithPadding,
                        top = metrics.headerHeight,
                        width = metrics.offsetColumn.widthWithPadding,
                        height = metrics.rowHeight * scrollContext.visibleRowCount,
                    ) {
                        drawRect(color = colors.offsetColumnContainerColor)
                    }
                    cell(
                        left = metrics.hexColumn.startWithPadding,
                        top = metrics.headerHeight,
                        width = metrics.hexColumn.widthWithPadding,
                        height = metrics.rowHeight * scrollContext.visibleRowCount,
                    ) {
                        drawRect(color = colors.hexColumnContainerColor)
                    }
                    cell(
                        left = metrics.asciiColumn.startWithPadding,
                        top = metrics.headerHeight,
                        width = metrics.asciiColumn.widthWithPadding,
                        height = metrics.rowHeight * scrollContext.visibleRowCount,
                    ) {
                        drawRect(color = colors.asciiColumnContainerColor)
                    }
                }

                var previousChunkIndex = -1L
                var previousChunk: Chunk? = null

                for (viewRowIndex in 0..<scrollContext.visibleRowCount) {
                    val modelRowIndex = viewRowIndex + scrollContext.visibleFirstRow
                    val y = metrics.headerHeight - scrollContext.pixelOffset + viewRowIndex * metrics.rowHeight

                    val rowStartOffset = modelRowIndex * HexViewerDefaults.BytesPerRow
                    val chunkIndex = rowStartOffset / state.chunkSize
                    val chunk = if (previousChunk != null && previousChunkIndex == chunkIndex) {
                        previousChunk
                    } else {
                        previousChunkIndex = chunkIndex
                        previousChunk = state.getChunk(chunkIndex, coroutineScope)
                        previousChunk
                    }
                    val rowStartOffsetWithinChunk = rowStartOffset.mod(state.chunkSize).toInt()

                    cell(
                        left = metrics.offsetColumn.startWithPadding, top = y,
                        width = metrics.offsetColumn.widthWithPadding, height = metrics.rowHeight,
                    ) {
                        drawAlignedText(
                            textMeasurer = textMeasurer,
                            text = rowStartOffset.toHexString(metrics.offsetColumnCellFormat),
                            style = typography.default,
                            alignment = Alignment.Center
                        )
                    }

                    for (columnIndex in 0..<HexViewerDefaults.BytesPerRow) {
                        val fileOffset = modelRowIndex * HexViewerDefaults.BytesPerRow + columnIndex
                        if (fileOffset >= state.fileSize) break

                        val inSelection = state.isOffsetSelected(fileOffset)
                        val hexCellX = metrics.hexColumn.start + columnIndex * metrics.hexColumn.cellWidth
                        val asciiCellX = metrics.asciiColumn.start + columnIndex * metrics.asciiColumn.cellWidth

                        val hexText: String
                        val hexTextStyle: TextStyle
                        val asciiText: String
                        val asciiTextStyle: TextStyle
                        when (chunk) {
                            is Chunk.Placeholder -> {
                                hexText = HexViewerDefaults.HexColumnPlaceholder
                                hexTextStyle = typography.placeholders
                                asciiText = HexViewerDefaults.AsciiColumnPlaceholder
                                asciiTextStyle = typography.placeholders
                            }

                            is Chunk.Loaded -> {
                                val b = chunk.data[rowStartOffsetWithinChunk + columnIndex]
                                hexText = b.toHexString(format = metrics.hexColumnCellFormat)
                                hexTextStyle = typography.default
                                if (b !in 32..<127) {
                                    asciiText = HexViewerDefaults.AsciiColumnUnprintable
                                    asciiTextStyle = typography.unprintableAscii
                                } else {
                                    asciiText = b.toInt().toChar().toString()
                                    asciiTextStyle = typography.default
                                }
                            }
                        }

                        cell(left = hexCellX, top = y, width = metrics.hexColumn.cellWidth, height = metrics.rowHeight) {
                            if (inSelection) {
                                drawRect(color = colors.selectionColors.backgroundColor)
                            }
                            drawAlignedText(
                                textMeasurer = textMeasurer,
                                text = hexText,
                                style = hexTextStyle,
                                alignment = Alignment.Center
                            )
                        }

                        cell(
                            left = asciiCellX, top = y,
                            width = metrics.asciiColumn.cellWidth, height = metrics.rowHeight,
                        ) {
                            if (inSelection) {
                                drawRect(color = colors.selectionColors.backgroundColor)
                            }
                            drawAlignedText(
                                textMeasurer = textMeasurer,
                                text = asciiText,
                                style = asciiTextStyle,
                                alignment = Alignment.Center
                            )
                        }
                    }
                }

                run {
                    // Sticky header
                    val y = 0

                    // Blank header fill, to fill in some otherwise unpainted space.
                    cell(
                        left = metrics.offsetColumn.startWithPadding, top = y,
                        width = metrics.asciiColumn.endWithPadding - metrics.offsetColumn.startWithPadding,
                        height = metrics.headerHeight,
                    ) {
                        drawRect(color = colors.headerContainerColor)
                    }

                    // Hex column labels
                    for (columnIndex in 0..<HexViewerDefaults.BytesPerRow) {
                        cell(
                            left = metrics.hexColumn.start + columnIndex * metrics.hexColumn.cellWidth, top = y,
                            width = metrics.hexColumn.cellWidth, height = metrics.headerHeight,
                        ) {
                            drawAlignedText(
                                textMeasurer = textMeasurer,
                                text = columnIndex.toHexString(format = metrics.hexColumnHeaderFormat),
                                style = typography.headers,
                                alignment = Alignment.Center,
                            )
                        }
                    }

                    // ASCII column label
                    cell(
                        left = metrics.asciiColumn.start, top = y,
                        width = metrics.asciiColumn.width, height = metrics.headerHeight,
                    ) {
                        drawAlignedText(
                            textMeasurer = textMeasurer,
                            text = decodedTextHeader,
                            style = typography.headers,
                            alignment = Alignment.CenterStart,
                        )
                    }
                }
            }
        }
    }
}
