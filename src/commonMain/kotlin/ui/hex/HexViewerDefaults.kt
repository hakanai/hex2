package garden.ephemeral.hex.ui.hex

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import garden.ephemeral.hex.util.ui.derivedColor

object HexViewerDefaults {
    val BytesPerRow get() = 16

    // TODO: Grouping bytes into groups of 4 too?

    val DefaultHexFormat = HexFormat.UpperCase
    val HexColumnPlaceholder get() = "\u00D7\u00D7"
    val AsciiColumnPlaceholder get() = "\u00D7"
    val AsciiColumnUnprintable get() = "."


    /**
     * Gets hex viewer colors.
     * If none of the parameters are provided, it returns the default colors.
     * In general, if a "container" color parameter is provided, the corresponding "content" parameter
     * will default to an appropriate color to render on top of that color.
     */
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor: Color = contentColorFor(containerColor),
        headerContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        headerContentColor: Color = contentColorFor(headerContainerColor),
        placeholderContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        unprintableContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        offsetColumnContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
        offsetColumnContentColor: Color = contentColorFor(offsetColumnContainerColor),
        hexColumnContainerColor: Color = containerColor,
        hexColumnContentColor: Color = contentColorFor(hexColumnContainerColor),
        asciiColumnContainerColor: Color = containerColor,
        asciiColumnContentColor: Color = contentColorFor(asciiColumnContainerColor),
        selectionColors: TextSelectionColors = LocalTextSelectionColors.current,
        cursorHighlightColor: Color = derivedColor(selectionColors.backgroundColor, 1.25f, -0.125f, 1.0f),
        cursorRowHighlightColor: Color = derivedColor(selectionColors.backgroundColor, 1.0f, 0.0f, 0.25f),
        errorContainerColor: Color = MaterialTheme.colorScheme.errorContainer,
        errorContentColor: Color = contentColorFor(errorContainerColor),
    ): HexViewerColors = HexViewerColors(
        containerColor = containerColor,
        contentColor = contentColor,
        headerContainerColor = headerContainerColor,
        headerContentColor = headerContentColor,
        placeholderContentColor = placeholderContentColor,
        unprintableAsciiContentColor = unprintableContentColor,
        offsetColumnContentColor = offsetColumnContentColor,
        offsetColumnContainerColor = offsetColumnContainerColor,
        hexColumnContentColor = hexColumnContentColor,
        hexColumnContainerColor = hexColumnContainerColor,
        asciiColumnContentColor = asciiColumnContentColor,
        asciiColumnContainerColor = asciiColumnContainerColor,
        selectionColors = selectionColors,
        cursorHighlightColor = cursorHighlightColor,
        cursorRowHighlightColor = cursorRowHighlightColor,
        errorContainerColor = errorContainerColor,
        errorContentColor = errorContentColor,
    )

    /**
     * Gets hex viewer typography.
     * If none of the parameters are provided, it returns the defaults.
     */
    @Composable
    fun typography(
        colors: HexViewerColors = colors(),

        // Our original default font used to be 12 pt monospaced, but times change.
        // In Swing, we defaulted to `TextArea.font`. Where are text areas in Compose?
        defaultFontFamily: FontFamily = FontFamily.Companion.Monospace,
        defaultFontSize: TextUnit = 16.sp,

        default: TextStyle = TextStyle.Companion.Default.copy(
            color = colors.contentColor,
            fontFamily = defaultFontFamily,
            fontSize = defaultFontSize,
        ),

        headers: TextStyle = default.copy(
            color = colors.headerContentColor,
        ),

        placeholderOpacity: Float = 0.38f,
        placeholders: TextStyle = default.copy(
            alpha = placeholderOpacity,
            brush = SolidColor(colors.placeholderContentColor),
        ),

        unprintableAsciiOpacity: Float = 0.38f,
        unprintableAscii: TextStyle = default.copy(
            alpha = unprintableAsciiOpacity,
            brush = SolidColor(colors.unprintableAsciiContentColor),
        ),
    ): HexViewerTypography = HexViewerTypography(
        default = default,
        headers = headers,
        placeholders = placeholders,
        unprintableAscii = unprintableAscii,
    )
}