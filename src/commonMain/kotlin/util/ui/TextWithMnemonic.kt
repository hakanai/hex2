package garden.ephemeral.hex.ui.menu

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Holds text and mnemonic, found together on menu items, buttons, etc.
 *
 * @property text the text.
 * @property mnemonic the mnemonic.
 */
data class TextWithMnemonic(val text: String, val mnemonic: Char)

/**
 * Loads a text with mnemonic from a string resource.
 *
 * @param resource the string resource key.
 * @return the text with mnemonic.
 * @throws IllegalArgumentException if the provided key was not found in the resources.
 */
@Composable
fun textWithMnemonic(resource: StringResource): TextWithMnemonic {
    val string = stringResource(resource)
    val ampersand = string.indexOf('&')
    require(ampersand >= 0) { "String resource $resource did not contain '&': $string"}
    return TextWithMnemonic(
        text = string.replaceRange(range = ampersand..ampersand, replacement = ""),
        mnemonic = string[ampersand + 1],
    )
}
