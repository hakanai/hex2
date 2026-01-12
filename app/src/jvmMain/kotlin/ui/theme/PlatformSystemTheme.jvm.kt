package garden.ephemeral.hex.ui.theme

import org.jetbrains.skiko.currentSystemTheme

// Reimplementation of a private utility in Compose
private fun org.jetbrains.skiko.SystemTheme.asComposeSystemTheme() : androidx.compose.ui.SystemTheme {
    return when (this) {
        org.jetbrains.skiko.SystemTheme.DARK -> androidx.compose.ui.SystemTheme.Dark
        org.jetbrains.skiko.SystemTheme.LIGHT -> androidx.compose.ui.SystemTheme.Light
        org.jetbrains.skiko.SystemTheme.UNKNOWN -> androidx.compose.ui.SystemTheme.Unknown
    }
}

// This implementation technically works on all skiko platforms, so if we
// wanted to support web as well, we could make a skikoMain and share them.
actual fun fetchCurrentSystemTheme(): androidx.compose.ui.SystemTheme {
    return currentSystemTheme.asComposeSystemTheme()
}

