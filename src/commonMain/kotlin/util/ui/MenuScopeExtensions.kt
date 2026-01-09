package garden.ephemeral.hex.util.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuScope
import org.jetbrains.compose.resources.StringResource

@Composable
fun MenuScope.Item(
    resource: StringResource,
    icon: Painter? = null,
    enabled: Boolean = true,
    shortcut: KeyShortcut? = null,
    onClick: () -> Unit
) {
    val (text, mnemonic) = textWithMnemonic(resource)
    Item(text = text, mnemonic = mnemonic, icon = icon, enabled = enabled, shortcut = shortcut, onClick = onClick)
}
