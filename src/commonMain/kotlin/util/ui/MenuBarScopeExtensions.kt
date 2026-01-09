package garden.ephemeral.hex.util.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.MenuBarScope
import androidx.compose.ui.window.MenuScope
import org.jetbrains.compose.resources.StringResource

@Composable
fun MenuBarScope.Menu(
    textWithMnemonic: StringResource,
    enabled: Boolean = true,
    content: @Composable MenuScope.() -> Unit,
) {
    val (text, mnemonic) = textWithMnemonic(textWithMnemonic)
    Menu(text = text, mnemonic = mnemonic, enabled = enabled, content = content)
}
