package garden.ephemeral.hex.prototype.undecorated

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.skiko.OS
import org.jetbrains.skiko.hostOs

object BetterMenuDefaults {

    // Weird off by one on the padding. When we ask for 15, we get 16 on the left. :(
    @Composable
    fun itemPadding(): PaddingValues = PaddingValues(start = 14.dp, end = 15.dp, top = 10.dp, bottom = 8.dp)

    @OptIn(ExperimentalTextApi::class)
    @Composable
    fun textStyle(): TextStyle =
        if (hostOs == OS.Windows) {
            // TODO: Compose should be respecting the Windows font scaling, but is not.
            //       Find a better way to do this workaround, which probably means reading the registry.
            // TODO: I tried to use Segoe UI Variable here to make it look right on Windows,
            //       but Compose (or Skia?) fails to resolve it.

            MaterialTheme.typography.labelLarge.copy(fontSize = 18.sp, lineHeight = 24.sp)
        } else {
            MaterialTheme.typography.labelLarge
        }

}