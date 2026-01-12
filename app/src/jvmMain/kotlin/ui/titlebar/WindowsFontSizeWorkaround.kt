package garden.ephemeral.hex.ui.titlebar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.sun.jna.Platform
import org.jetbrains.jewel.foundation.theme.LocalTextStyle

@Composable
fun WindowsFontSizeWorkaround(content: @Composable () -> Unit) {
    if (Platform.isWindows()) {
        // Fonts are way too small on Windows.

        // Microsoft say:
        // "The window title should use the Segoe UI Variable (if available) or Segoe UI font."
        //
        // FontFamily.Default on Windows returns the default system font.
        // I have tried loading Segoe UI with Skiko, and it just refuses to load it,
        // even if you pass in all those variable parameters.
        //
        // "The window title should use caption style text (see XAML type ramp)."
        // Caption style text is 12 pt. My system is set to scale 150%, so I see 18 pt as normal.
        // So getting it right is going to require reading that scale setting.


        // I figured setting a similar size and fixing it to that size would make sure it looks
        // more like a native window. I could be wrong, modern Windows might grow the title bars
        // when you increase the font scaling.
        val textStyle = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = with(LocalDensity.current) { 18.dp.toSp() }
        )

        CompositionLocalProvider(LocalTextStyle provides textStyle) {
            content()
        }
    } else {
        content()
    }
}
