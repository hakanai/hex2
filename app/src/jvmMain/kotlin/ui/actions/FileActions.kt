package garden.ephemeral.hex.ui.actions

import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.menu_item_exit
import garden.ephemeral.hex.generated.resources.menu_item_new
import garden.ephemeral.hex.generated.resources.menu_item_new_keybinding
import garden.ephemeral.hex.generated.resources.menu_item_open
import garden.ephemeral.hex.generated.resources.menu_item_open_keybinding
import garden.ephemeral.hex.generated.resources.menu_item_save
import garden.ephemeral.hex.generated.resources.menu_item_save_as
import garden.ephemeral.hex.generated.resources.menu_item_save_as_keybinding
import garden.ephemeral.hex.generated.resources.menu_item_save_keybinding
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
        keybinding = Res.string.menu_item_new_keybinding,
    ) {
        // TODO: Prompt for binary file to open
        // TODO: Create new unsaved notebook
        // TODO: Window dirty marker how?
        TODO("Implement the rest of the New action")
    })

    put(Open, Action(
        textWithMnemonic = Res.string.menu_item_open,
        keybinding = Res.string.menu_item_open_keybinding,
    ) {
        // TODO: Prompt for notebook file to open
        // TODO: Open notebook
        TODO("Implement the rest of the Open action")
    })

    put(Save, Action(
        textWithMnemonic = Res.string.menu_item_save,
        keybinding = Res.string.menu_item_save_keybinding,
    ) {
        // TODO: Save notebook
    })

    put(SaveAs, Action(
        textWithMnemonic = Res.string.menu_item_save_as,
        keybinding = Res.string.menu_item_save_as_keybinding,
        shouldBeEnabled = {
            // TODO: Disable Save As if document has never been saved
            true
        },
    ) {
        // TODO: Prompt for new filename for notebook file
        // TODO: Save notebook
        TODO("Implement the rest of the Save As action")
    })

    put(Exit, Action(textWithMnemonic = Res.string.menu_item_exit) {
        // TODO: Quit / Exit
    })
}
