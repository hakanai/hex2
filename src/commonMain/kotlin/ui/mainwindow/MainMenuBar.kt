package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.menu_edit
import garden.ephemeral.hex.generated.resources.menu_file
import garden.ephemeral.hex.generated.resources.menu_help
import garden.ephemeral.hex.generated.resources.menu_item_about
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.menu.Item
import garden.ephemeral.hex.ui.menu.Menu

@Composable
fun FrameWindowScope.MainMenuBar(state: AppState) {
    MenuBar {
        Menu(resource = Res.string.menu_file) {
            // TODO: New
            // TODO: Open
            // TODO: Save
            // TODO: Save As
            // TODO: Quit / Exit
        }
        Menu(resource = Res.string.menu_edit) {
            // TODO: What do we need?
        }
        Menu(resource = Res.string.menu_help) {
            Item(resource = Res.string.menu_item_about) {
                state.showAboutDialog = true
            }
        }
    }
}
