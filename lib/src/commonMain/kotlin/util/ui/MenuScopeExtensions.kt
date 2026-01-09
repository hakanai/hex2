package garden.ephemeral.hex.util.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.window.MenuScope
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MenuScope.Item(
    action: Action
) = Item(
    textWithMnemonic = action.textWithMnemonic,
    enabled = action.shouldBeEnabled(),
    shortcut = action.shortcut,
    onClick = action.execute,
)

@Composable
fun MenuScope.Item(
    textWithMnemonic: StringResource,
    shortcut: StringResource? = null,
    icon: Painter? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val (text, mnemonic) = textWithMnemonic(textWithMnemonic)
    val keyShortcut = shortcut?.let { stringResource(it).toComposeKeyShortcut() }
    Item(
        text = text,
        mnemonic = mnemonic,
        icon = icon,
        enabled = enabled,
        shortcut = keyShortcut,
        onClick = onClick
    )
}
