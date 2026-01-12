package garden.ephemeral.hex.ui.titlebar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberComponentRectPositionProvider
import garden.ephemeral.hex.util.ui.TextWithMnemonic
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.ui.component.Popup
import org.jetbrains.jewel.ui.component.Text

@Composable
fun MenuItemView(textWithMnemonic: TextWithMnemonic, mnemonicsVisible: Boolean) {
    println("Tooltip visible? $mnemonicsVisible")

    // TODO: Try and get this style to work. It's tricky with the edge cases,
    //       you have to know which direction a menu is popping out. Maybe we add
    //       anchor/alignment/offset parameters, or simplify it further to our own enum.
    // Style A
    Box {
        if (mnemonicsVisible) {
            Popup(
                popupPositionProvider = rememberComponentRectPositionProvider(),
                onDismissRequest = { },
                cornerSize = ZeroCornerSize,
            ) {
                Text(
                    text = textWithMnemonic.mnemonic.toString(),
                    modifier = Modifier
                        .background(color = JewelTheme.globalColors.borders.disabled)
                        .padding(2.dp)
                )
            }
        }
        Text(text = textWithMnemonic.text)
    }


//    if (mnemonicsVisible) {
//        Text(text = textWithMnemonic.withMnemonicUnderlined())
//    } else {
//        Text(text = textWithMnemonic.text)
//    }
}
