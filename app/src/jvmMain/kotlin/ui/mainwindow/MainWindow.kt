package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.unit.dp
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.titlebar.MainTitleBar
import garden.ephemeral.hex.ui.titlebar.WindowsFontSizeWorkaround
import garden.ephemeral.hex.viewer.BinaryFileState
import garden.ephemeral.hex.viewer.HexViewer
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.jewel.window.DecoratedWindow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainWindow(state: MainWindowState?, appState: AppState, onClose: () -> Unit) {
    // TODO: Roll menuMnemonicsVisible into AppState
    var menuMnemonicsVisible by remember { mutableStateOf(false) }

    DecoratedWindow(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        onKeyEvent = { event ->
            // Watch for pressing Alt, but don't consume the event.
            if (event.key == Key.AltLeft || event.key == Key.AltRight) {
                menuMnemonicsVisible = event.isAltPressed
            }
            false
        }
    ) {
        WindowsFontSizeWorkaround {
            MainTitleBar(appState, menuMnemonicsVisible)
        }

        if (state != null) {
            MainWindowContent(state)
        } else {
            NoContentPlaceholder()
        }
    }
}

@Composable
private fun MainWindowContent(state: MainWindowState) {
    LaunchedEffect(state.viewerState.filePath, state.viewerState.fileSystem) {
        state.viewerState.open(this)
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(16.dp)) {
            // TODO: Move these overlays into the hex viewer itself?
            when (val openState = state.viewerState.openState) {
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
