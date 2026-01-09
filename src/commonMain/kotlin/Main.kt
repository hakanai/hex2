package garden.ephemeral.hex

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.remember
import androidx.compose.ui.window.application
import garden.ephemeral.hex.ui.AboutDialog
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.mainwindow.MainWindow
import garden.ephemeral.hex.ui.mainwindow.MainWindowState

fun main() = application {
    val appState = remember { AppState() }

    val mainWindowState: MainWindowState? = null

    MaterialTheme(colorScheme = darkColorScheme()) {
        MainWindow(state = mainWindowState, appState = appState, onClose = ::exitApplication)

        // TODO: For multi-window support, we have to find a way to get this out of MainWindow!
        AboutDialog(
            visible = appState.showAboutDialog,
            onCloseRequest = { appState.showAboutDialog = false },
        )
    }
}
