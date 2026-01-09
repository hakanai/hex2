package garden.ephemeral.hex.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

@Immutable
class HexViewerMetrics(digitSize: IntSize, val fileSize: Long) {
    val digitWidth: Int = digitSize.width
    val digitHeight: Int = digitSize.height
    val halfDigitWidth = (digitWidth * 0.5f).roundToInt()
    val halfDigitHeight = (digitHeight * 0.5f).roundToInt()
    val quarterDigitHeight = (halfDigitHeight * 0.5f).roundToInt()

    val rowHeight = digitHeight + quarterDigitHeight
    val headerHeight = digitHeight + quarterDigitHeight
    val offsetColumnDigits = fileSize.toHexString().trimStart('0').length.coerceAtLeast(1)
    val columnSpacing = digitWidth

    val offsetColumn = ForColumn(
        paddingBefore = digitWidth + halfDigitWidth,
        paddingAfter = halfDigitWidth,
        startWithPadding = 0,
        cellWidth = digitWidth * offsetColumnDigits,
        cellCount = 1,
    )
    val hexColumn = ForColumn(
        paddingBefore = 0,
        paddingAfter = 0,
        startWithPadding = offsetColumn.endWithPadding + columnSpacing,
        cellWidth = digitWidth * 3,
        cellCount = HexViewerDefaults.BytesPerRow,
    )
    val asciiColumn = ForColumn(
        paddingBefore = digitWidth,
        paddingAfter = digitWidth,
        startWithPadding = hexColumn.endWithPadding + columnSpacing,
        cellWidth = digitWidth,
        cellCount = HexViewerDefaults.BytesPerRow,
    )

    val totalHeight = ((fileSize + (HexViewerDefaults.BytesPerRow - 1)) / HexViewerDefaults.BytesPerRow) * rowHeight

    val offsetColumnCellFormat = HexFormat {
        number.minLength = offsetColumnDigits
        number.removeLeadingZeros = true
    }

    val hexColumnHeaderFormat = HexFormat {
        number.minLength = 1
        number.removeLeadingZeros = true
        number.prefix = " "
    }

    val hexColumnCellFormat = HexFormat {
    }

    data class ForColumn(
        val paddingBefore: Int,
        val paddingAfter: Int,
        val startWithPadding: Int,
        val start: Int = startWithPadding + paddingBefore,
        val cellWidth: Int,
        val cellCount: Int,
        val width: Int = cellWidth * cellCount,
        val end: Int = start + width,
        val endWithPadding: Int = end + paddingAfter,
        val widthWithPadding: Int = endWithPadding - startWithPadding,
    )
}

@Composable
fun rememberHexViewerMetrics(
    fileSize: Long,
    typography: HexViewerTypography,
    textMeasurer: TextMeasurer,
): HexViewerMetrics = remember(fileSize, typography, textMeasurer) {
    val digitSize = textMeasurer.measure(text = "0", style = typography.default).size
    HexViewerMetrics(fileSize = fileSize, digitSize = digitSize)
}
