package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.viewer.BinaryFileState
import garden.ephemeral.hex.viewer.HexViewer
import org.jetbrains.compose.resources.painterResource

@Composable
fun MainWindow(state: MainWindowState?, appState: AppState, onClose: () -> Unit) {
    Window(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        onKeyEvent = { event ->
            false
        }
    ) {
        MainMenuBar(appState)

        if (state != null) {
            MainWindowContent(state)
        } else {
            NoContentPlaceholder()
        }
    }
}

@Composable
private fun MainWindowContent(state: MainWindowState) {
    LaunchedEffect(state.viewerState.binaryFileState.filePath, state.viewerState.binaryFileState.fileSystem) {
        state.viewerState.binaryFileState.open(this)
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(16.dp)) {
            // TODO: Move these overlays into the hex viewer itself?
            when (val openState = state.viewerState.binaryFileState.openState) {
                is BinaryFileState.Closed -> {}

                // TODO: I haven't seen this shown yet. Somehow we never get the Opening state?!
                is BinaryFileState.Opening -> LoadingOverlay()

                is BinaryFileState.Opened -> HexViewer(state = state.viewerState)

                is BinaryFileState.OpenFailed -> ErrorOverlay(error = openState.error)
            }
        }
    }
}

@Composable
private fun NoContentPlaceholder() {
    Surface(modifier = Modifier.fillMaxSize()) {
        // TODO: Content, or make a separate window for when nothing is open?
    }
}
