package garden.ephemeral.hex.ui.actions

import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.menu_item_exit
import garden.ephemeral.hex.generated.resources.menu_item_new
import garden.ephemeral.hex.generated.resources.menu_item_new_shortcut
import garden.ephemeral.hex.generated.resources.menu_item_open
import garden.ephemeral.hex.generated.resources.menu_item_open_shortcut
import garden.ephemeral.hex.generated.resources.menu_item_save
import garden.ephemeral.hex.generated.resources.menu_item_save_as
import garden.ephemeral.hex.generated.resources.menu_item_save_as_shortcut
import garden.ephemeral.hex.generated.resources.menu_item_save_shortcut
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.util.ui.Action
import garden.ephemeral.hex.util.ui.ActionMap

val New = ActionMap.Key("new")
val Open = ActionMap.Key("open")
val Save = ActionMap.Key("save")
val SaveAs = ActionMap.Key("save_as")
val Exit = ActionMap.Key("exit")

fun createFileActions(state: AppState) = ActionMap {
    put(New, Action(
        textWithMnemonic = Res.string.menu_item_new,
        shortcut = Res.string.menu_item_new_shortcut,
    ) {
        // TODO: Prompt for binary file to open
        // TODO: Create new unsaved notebook
        // TODO: Window dirty marker how?
        println("New action handler called")
    })

    put(Open, Action(
        textWithMnemonic = Res.string.menu_item_open,
        shortcut = Res.string.menu_item_open_shortcut,
    ) {
        // TODO: Prompt for notebook file to open
        // TODO: Open notebook
        println("Open action handler called")
    })

    put(Save, Action(
        textWithMnemonic = Res.string.menu_item_save,
        shortcut = Res.string.menu_item_save_shortcut,
    ) {
        // TODO: Save notebook
    })

    put(SaveAs, Action(
        textWithMnemonic = Res.string.menu_item_save_as,
        shortcut = Res.string.menu_item_save_as_shortcut,
        shouldBeEnabled = {
            // TODO: Disable Save As if document has never been saved
            true
        },
    ) {
        // TODO: Prompt for new filename for notebook file
        // TODO: Save notebook
    })

    put(Exit, Action(textWithMnemonic = Res.string.menu_item_exit) {
        // TODO: Quit / Exit
    })
}
