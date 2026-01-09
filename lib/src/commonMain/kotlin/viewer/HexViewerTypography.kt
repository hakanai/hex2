package garden.ephemeral.hex.viewer

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * Container for the various font styles used by the hex viewer.
 *
 * To get the default set of typography, see [HexViewerDefaults.typography].
 */
@Immutable
class HexViewerTypography(
    val default: TextStyle,
    val headers: TextStyle,
    val placeholders: TextStyle,
    val unprintableAscii: TextStyle,
) {
    /**
     * Returns a copy of this [HexViewerTypography], optionally overriding some values.
     * `null` values will result in using the existing value.
     */
    fun copy(
        default: TextStyle? = this.default,
        headers: TextStyle? = this.headers,
        placeholders: TextStyle? = this.placeholders,
        unprintableAscii: TextStyle? = this.unprintableAscii,
    ) =
        HexViewerTypography(
            default = default.takeOrElse { this.default },
            headers = headers.takeOrElse { this.headers },
            placeholders = placeholders.takeOrElse { this.placeholders },
            unprintableAscii = unprintableAscii.takeOrElse { this.unprintableAscii },
        )

    internal fun TextStyle?.takeOrElse(block: () -> TextStyle): TextStyle = this ?: block()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HexViewerTypography) return false

        if (default != other.default) return false
        if (headers != other.headers) return false
        if (placeholders != other.placeholders) return false
        if (unprintableAscii != other.unprintableAscii) return false

        return true
    }

    override fun hashCode(): Int {
        var result = default.hashCode()
        result = 31 * result + headers.hashCode()
        result = 31 * result + placeholders.hashCode()
        result = 31 * result + unprintableAscii.hashCode()
        return result
    }
}
