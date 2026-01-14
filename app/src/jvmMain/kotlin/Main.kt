package garden.ephemeral.hex

import androidx.compose.runtime.remember
import androidx.compose.ui.window.application
import garden.ephemeral.hex.binary.io.Path
import garden.ephemeral.hex.binary.mapped.MappedFileSystems
import garden.ephemeral.hex.ui.AboutDialog
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.mainwindow.MainWindow
import garden.ephemeral.hex.ui.mainwindow.MainWindowState
import garden.ephemeral.hex.ui.theme.AppTheme
import garden.ephemeral.hex.ui.theme.GlobalAppThemeProvider
import garden.ephemeral.hex.viewer.createHexViewerState

/**
 * Main entry point for desktop applications.
 */
fun main() = application {
    val appState = remember { AppState() }
    GlobalAppThemeProvider {

        // val mainWindowState: MainWindowState? = null

        // TODO: Delete before comGlobalAppThemeProvidermit
        val mainWindowState = MainWindowState(
            createHexViewerState(
                filePath = Path("../gradle/wrapper/gradle-wrapper.jar"),
                fileSystem = MappedFileSystems.System,
            )
        )

        AppTheme {
            MainWindow(state = mainWindowState, appState = appState, onClose = ::exitApplication)

            // TODO: For multi-window support, we have to find a way to get this out of MainWindow!
            AboutDialog(
                visible = appState.showAboutDialog,
                onCloseRequest = { appState.showAboutDialog = false },
            )
        }
    }
}
