package garden.ephemeral.hex.ui.hex

import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse

/**
 * Colors the hex viewer is either using, or plans to use.
 *
 * To get the default set of colors, see [garden.ephemeral.hex.ui.HexViewerDefaults.colors].
 */
@Immutable
class HexViewerColors(
    val containerColor: Color,
    val contentColor: Color,
    val headerContainerColor: Color,
    val headerContentColor: Color,
    // TODO: Consider having focused vs. unfocused vs. disabled for container colour.
    val placeholderContentColor: Color,
    val unprintableAsciiContentColor: Color,
    val offsetColumnContentColor: Color,
    val offsetColumnContainerColor: Color,
    val hexColumnContentColor: Color,
    val hexColumnContainerColor: Color,
    val asciiColumnContentColor: Color,
    val asciiColumnContainerColor: Color,
    val selectionColors: TextSelectionColors,
    val cursorHighlightColor: Color,
    val cursorRowHighlightColor: Color,
    val errorContainerColor: Color,
    val errorContentColor: Color,
) {

    /**
     * Returns a copy of this [HexViewerColors], optionally overriding some values.
     * This uses `Color.Unspecified` to mean “use the value from the source”.
     */
    fun copy(
        containerColor: Color = this.containerColor,
        contentColor: Color = this.contentColor,
        headerContainerColor: Color = this.headerContainerColor,
        headerContentColor: Color = this.headerContentColor,
        placeholderContentColor: Color = this.placeholderContentColor,
        unprintableContentColor: Color = this.unprintableAsciiContentColor,
        offsetColumnContentColor: Color = this.offsetColumnContentColor,
        offsetColumnContainerColor: Color = this.offsetColumnContainerColor,
        hexColumnContentColor: Color = this.hexColumnContentColor,
        hexColumnContainerColor: Color = this.hexColumnContainerColor,
        asciiColumnContentColor: Color = this.asciiColumnContentColor,
        asciiColumnContainerColor: Color = this.asciiColumnContainerColor,
        selectionColors: TextSelectionColors? = this.selectionColors,
        cursorHighlightColor: Color = this.cursorHighlightColor,
        cursorRowHighlightColor: Color = this.cursorRowHighlightColor,
        errorContainerColor: Color = this.errorContainerColor,
        errorContentColor: Color = this.errorContentColor,
    ) =
        HexViewerColors(
            containerColor = containerColor.takeOrElse { this.containerColor },
            contentColor = contentColor.takeOrElse { this.contentColor },
            headerContainerColor = headerContainerColor.takeOrElse { this.headerContainerColor },
            headerContentColor = headerContentColor.takeOrElse { this.headerContentColor },
            placeholderContentColor = placeholderContentColor.takeOrElse { this.placeholderContentColor },
            unprintableAsciiContentColor = unprintableContentColor.takeOrElse { this.unprintableAsciiContentColor },
            offsetColumnContentColor = offsetColumnContentColor.takeOrElse { this.offsetColumnContentColor },
            offsetColumnContainerColor = offsetColumnContainerColor.takeOrElse { this.offsetColumnContainerColor },
            hexColumnContentColor = hexColumnContentColor.takeOrElse { this.hexColumnContentColor },
            hexColumnContainerColor = hexColumnContainerColor.takeOrElse { this.hexColumnContainerColor },
            asciiColumnContentColor = asciiColumnContentColor.takeOrElse { this.asciiColumnContentColor },
            asciiColumnContainerColor = asciiColumnContainerColor.takeOrElse { this.asciiColumnContainerColor },
            selectionColors = selectionColors.takeOrElse { this.selectionColors },
            cursorHighlightColor = cursorHighlightColor.takeOrElse { this.cursorHighlightColor },
            cursorRowHighlightColor = cursorRowHighlightColor.takeOrElse { this.cursorRowHighlightColor },
            errorContainerColor = errorContainerColor.takeOrElse { this.errorContainerColor },
            errorContentColor = errorContentColor.takeOrElse { this.errorContentColor },
        )

    internal fun TextSelectionColors?.takeOrElse(
        block: () -> TextSelectionColors
    ): TextSelectionColors = this ?: block()


    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HexViewerColors) return false

        if (containerColor != other.containerColor) return false
        if (contentColor != other.contentColor) return false
        if (headerContainerColor != other.headerContainerColor) return false
        if (headerContentColor != other.headerContentColor) return false
        if (placeholderContentColor != other.placeholderContentColor) return false
        if (unprintableAsciiContentColor != other.unprintableAsciiContentColor) return false
        if (offsetColumnContentColor != other.offsetColumnContentColor) return false
        if (offsetColumnContainerColor != other.offsetColumnContainerColor) return false
        if (hexColumnContentColor != other.hexColumnContentColor) return false
        if (hexColumnContainerColor != other.hexColumnContainerColor) return false
        if (asciiColumnContentColor != other.asciiColumnContentColor) return false
        if (asciiColumnContainerColor != other.asciiColumnContainerColor) return false
        if (selectionColors != other.selectionColors) return false
        if (cursorHighlightColor != other.cursorHighlightColor) return false
        if (cursorRowHighlightColor != other.cursorRowHighlightColor) return false
        if (errorContainerColor != other.errorContainerColor) return false
        if (errorContentColor != other.errorContentColor) return false

        return true
    }

    override fun hashCode(): Int {
        var result = containerColor.hashCode()
        result = 31 * result + contentColor.hashCode()
        result = 31 * result + headerContainerColor.hashCode()
        result = 31 * result + headerContentColor.hashCode()
        result = 31 * result + placeholderContentColor.hashCode()
        result = 31 * result + unprintableAsciiContentColor.hashCode()
        result = 31 * result + offsetColumnContentColor.hashCode()
        result = 31 * result + offsetColumnContainerColor.hashCode()
        result = 31 * result + hexColumnContentColor.hashCode()
        result = 31 * result + hexColumnContainerColor.hashCode()
        result = 31 * result + asciiColumnContentColor.hashCode()
        result = 31 * result + asciiColumnContainerColor.hashCode()
        result = 31 * result + selectionColors.hashCode()
        result = 31 * result + cursorHighlightColor.hashCode()
        result = 31 * result + cursorRowHighlightColor.hashCode()
        result = 31 * result + errorContainerColor.hashCode()
        result = 31 * result + errorContentColor.hashCode()
        return result
    }
}
