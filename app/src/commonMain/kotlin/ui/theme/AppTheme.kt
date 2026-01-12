package garden.ephemeral.hex.ui.theme

import androidx.compose.foundation.DarkDefaultContextMenuRepresentation
import androidx.compose.foundation.LocalContextMenuRepresentation
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    // XXX: Would like to do dynamic color scheme too but that feature is consistently Android-only.
    // XXX: The Material Theme Builder gave us four extra color schemes this export, but we have no way to use them
    //      because there is no concept of contrast mode in here.
    val colorScheme = if (isSystemInDarkTheme()) darkScheme else lightScheme

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalContextMenuRepresentation provides DarkDefaultContextMenuRepresentation) {
            content()
        }
    }
}
