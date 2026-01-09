package garden.ephemeral.hex.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import garden.ephemeral.hex.ui.mainwindow.MainWindowState

/**
 * State container for the entire application.
 */
class AppState {
    // TODO: Transition to a list of main window states
    var mainWindowState by mutableStateOf(null as MainWindowState?)
    var showAboutDialog by mutableStateOf(false)
}
