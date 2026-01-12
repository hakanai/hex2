package garden.ephemeral.hex.util.ui

import org.jetbrains.compose.resources.StringResource

/**
 * A bunch of information about a single UI action.
 *
 * @property textWithMnemonic text and mnemonic to use when displaying the action on menus, buttons, etc.
 * @property keybinding an optional keybinding to execute the action.
 * @property shouldBeEnabled a function to test whether the action should be enabled.
 *   Defaults to always.
 * @property execute a function that executes the action.
 */
class Action(
    val textWithMnemonic: StringResource,
    val keybinding: StringResource? = null,
    val shouldBeEnabled: () -> Boolean = { true },
    val execute: () -> Unit,
)