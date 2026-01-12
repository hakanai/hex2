package garden.ephemeral.hex.ui.titlebar

import garden.ephemeral.hex.util.ui.Action
import garden.ephemeral.hex.util.ui.TextWithMnemonic
import garden.ephemeral.hex.util.ui.getTextWithMnemonic
import garden.ephemeral.hex.util.ui.textWithMnemonic
import garden.ephemeral.hex.util.ui.toJewelKeybinding
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.jewel.ui.component.MenuScope
import org.jetbrains.jewel.ui.component.separator

interface JewelMenuScope {
    fun submenu(
        textWithMnemonic: TextWithMnemonic,
        enabled: Boolean = true,
        content: JewelMenuScope.() -> Unit,
    )

    fun submenu(
        textWithMnemonic: String,
        enabled: Boolean = true,
        content: JewelMenuScope.() -> Unit,
    ) = submenu(textWithMnemonic(textWithMnemonic), enabled, content)

    suspend fun submenu(
        textWithMnemonic: StringResource,
        enabled: Boolean = true,
        content: JewelMenuScope.() -> Unit,
    ) = submenu(getTextWithMnemonic(textWithMnemonic), enabled, content)

    fun item(
        textWithMnemonic: TextWithMnemonic,
        keybinding: Set<String>? = null,
        enabled: Boolean = true,
        onClick: () -> Unit,
    )

    fun item(
        textWithMnemonic: String,
        keybinding: Set<String>? = null,
        enabled: Boolean = true,
        onClick: () -> Unit,
    ) =
        item(textWithMnemonic(textWithMnemonic), keybinding, enabled, onClick)

    suspend fun item(
        textWithMnemonic: StringResource,
        keybinding: Set<String>? = null,
        enabled: Boolean = true,
        onClick: () -> Unit,
    ) =
        item(getTextWithMnemonic(textWithMnemonic), keybinding, enabled, onClick)

    suspend fun item(action: Action) {
        val keybinding = action.keybinding
            ?.let { getString(it) }
            ?.toJewelKeybinding()

        item(
            textWithMnemonic = action.textWithMnemonic,
            keybinding = keybinding,
            enabled = action.shouldBeEnabled(),
            onClick = action.execute,
        )
    }

    fun separator()
}

private class JewelMenuScopeImpl(
    private val scope: MenuScope,
    private val mnemonicsVisible: Boolean,
) : JewelMenuScope {
    override fun submenu(
        textWithMnemonic: TextWithMnemonic,
        enabled: Boolean,
        content: JewelMenuScope.() -> Unit
    ) {
        scope.submenu(
            enabled = enabled,
            // TODO: Test whether we also need special trimming for submenus.
            submenu = {
                val scope = JewelMenuScope(scope = this, mnemonicsVisible = mnemonicsVisible)
                scope.content()
            },
        ) {
            MenuItemView(textWithMnemonic, mnemonicsVisible)
        }
    }

    override fun item(
        textWithMnemonic: TextWithMnemonic,
        keybinding: Set<String>?,
        enabled: Boolean,
        onClick: () -> Unit,
    ) {
        scope.selectableItem(selected = false, keybinding = keybinding, onClick = onClick, enabled = enabled) {
            MenuItemView(textWithMnemonic, mnemonicsVisible)
        }
    }

    override fun separator() {
        scope.separator()
    }
}

fun JewelMenuScope(scope: MenuScope, mnemonicsVisible: Boolean): JewelMenuScope =
    JewelMenuScopeImpl(scope = scope, mnemonicsVisible = mnemonicsVisible)
