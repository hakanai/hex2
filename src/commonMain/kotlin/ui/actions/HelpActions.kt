package garden.ephemeral.hex.ui.actions

import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.menu_item_about
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.util.ui.Action
import garden.ephemeral.hex.util.ui.ActionMap

val About = ActionMap.Key("about")

fun createHelpActions(state: AppState) = ActionMap {
    put(About, Action(textWithMnemonic = Res.string.menu_item_about) {
        state.showAboutDialog = true
    })
}
