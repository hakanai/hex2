package garden.ephemeral.hex.ui.mainwindow

import garden.ephemeral.hex.viewer.HexViewerState
import java.lang.AutoCloseable

class MainWindowState(
    val viewerState: HexViewerState,
): AutoCloseable by viewerState {

}
