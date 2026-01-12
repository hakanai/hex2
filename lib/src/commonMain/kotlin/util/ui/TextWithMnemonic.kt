package garden.ephemeral.hex.util.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * Holds text and mnemonic, found together on menu items, buttons, etc.
 *
 * @property text the text.
 * @property mnemonic the mnemonic.
 */
data class TextWithMnemonic(val text: String, val mnemonic: Char) {
    /**
     * Converts to an [AnnotatedString] suitable for display.
     */
    fun withMnemonicUnderlined(): AnnotatedString = buildAnnotatedString {
        append(text)
        val firstIndex = text.indexOf(mnemonic, ignoreCase = true)
        if (firstIndex >= 0) {
            addStyle(SpanStyle(textDecoration = TextDecoration.Underline), firstIndex, firstIndex + 1)
        }
    }
}

private fun textWithMnemonicCommon(string: String, context: () -> String): TextWithMnemonic {
    val ampersand = string.indexOf('&')
    require(ampersand >= 0) { "${context()} did not contain '&': $string"}
    return TextWithMnemonic(
        text = string.replaceRange(range = ampersand..ampersand, replacement = ""),
        mnemonic = string[ampersand + 1],
    )
}

/**
 * Creates a [TextWithMnemonic] from a string with '&' before the mnemonic.
 *
 * @return the text with mnemonic.
 */
fun textWithMnemonic(string: String): TextWithMnemonic {
    return textWithMnemonicCommon(string) { "String literal \"$string\"" }
}

/**
 * Loads a text with mnemonic from a string resource.
 *
 * This alternative is appropriate for calling from Composable functions.
 *
 * @param resource the string resource key.
 * @return the text with mnemonic.
 * @throws IllegalArgumentException if the provided key was not found in the resources.
 * @see [getTextWithMnemonic]
 */
@Composable
fun textWithMnemonic(resource: StringResource): TextWithMnemonic {
    val string = stringResource(resource)
    return textWithMnemonicCommon(string) { "String resource $resource" }
}

/**
 * Loads a text with mnemonic from a string resource.
 *
 * This alternative is appropriate for calling from suspend functions.
 *
 * @param resource the string resource key.
 * @return the text with mnemonic.
 * @throws IllegalArgumentException if the provided key was not found in the resources.
 * @see [textWithMnemonic]
 */
suspend fun getTextWithMnemonic(resource: StringResource): TextWithMnemonic {
    val string = getString(resource)
    return textWithMnemonicCommon(string) { "String resource $resource" }
}
