package garden.ephemeral.hex.ui.datatransfer

import androidx.compose.ui.platform.ClipEntry
import garden.ephemeral.hex.ui.mainwindow.MainWindowState

/**
 * Creates a native clip entry for a binary selection, suitable for using
 * as [ClipEntry.nativeClipEntry] on the current platform.
 *
 * @param state the state of the main window.
 * @param range the range of bytes the user had selected when they performed the Copy operation.
 * @return a native clip entry.
 */
expect fun createNativeClipEntryForBinarySelection(state: MainWindowState, range: LongRange): Any
