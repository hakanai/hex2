package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import garden.ephemeral.hex.ui.titlebar.JewelMenuBar

@Composable
fun MainMenuBar(
    state: AppState,
    mnemonicsVisible: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val fileActions = createFileActions(state)
    val helpActions = createHelpActions(state)

    // It's less than ideal that one level of this DSL is Composable
    // and the next level is not.
    JewelMenuBar(mnemonicsVisible = mnemonicsVisible, modifier = modifier) {
        Menu(textWithMnemonic = Res.string.menu_file) {
            item(action = fileActions[New])
            item(action = fileActions[Open])
            item(action = fileActions[Save])
            item(action = fileActions[SaveAs])
            separator()
            item(action = fileActions[Exit])
        }
        Menu(textWithMnemonic = Res.string.menu_edit) {
            // TODO: What do we need?
        }
        Menu(textWithMnemonic = Res.string.menu_help) {
            item(action = helpActions[About])
        }
    }
}
