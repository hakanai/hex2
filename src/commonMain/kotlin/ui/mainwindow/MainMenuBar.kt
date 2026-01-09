package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.menu_edit
import garden.ephemeral.hex.generated.resources.menu_file
import garden.ephemeral.hex.generated.resources.menu_help
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.actions.About
import garden.ephemeral.hex.ui.actions.Exit
import garden.ephemeral.hex.ui.actions.New
import garden.ephemeral.hex.ui.actions.Open
import garden.ephemeral.hex.ui.actions.Save
import garden.ephemeral.hex.ui.actions.SaveAs
import garden.ephemeral.hex.ui.actions.createFileActions
import garden.ephemeral.hex.ui.actions.createHelpActions
import garden.ephemeral.hex.util.ui.Item
import garden.ephemeral.hex.util.ui.Menu

@Composable
fun FrameWindowScope.MainMenuBar(state: AppState) {
    val fileActions = createFileActions(state)
    val helpActions = createHelpActions(state)

    MenuBar {
        Menu(textWithMnemonic = Res.string.menu_file) {
            Item(action = fileActions[New])
            Item(action = fileActions[Open])
            Item(action = fileActions[Save])
            Item(action = fileActions[SaveAs])
            Separator()
            Item(action = fileActions[Exit])
        }
        Menu(textWithMnemonic = Res.string.menu_edit) {
            // TODO: What do we need?
        }
        Menu(textWithMnemonic = Res.string.menu_help) {
            Item(action = helpActions[About])
        }
    }
}
