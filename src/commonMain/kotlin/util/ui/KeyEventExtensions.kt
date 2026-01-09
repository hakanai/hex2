package garden.ephemeral.hex.util.ui

import androidx.compose.ui.input.key.KeyEvent
import java.awt.Toolkit

val KeyEvent.isMenuShortcutKeyPressed get(): Boolean {
    val mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()
    val modifiers = (nativeKeyEvent as java.awt.event.KeyEvent).modifiersEx
    return (modifiers and mask) != 0
}
