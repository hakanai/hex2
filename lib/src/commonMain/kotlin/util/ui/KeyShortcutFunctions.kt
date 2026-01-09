package garden.ephemeral.hex.util.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import java.awt.event.InputEvent
import javax.swing.KeyStroke

/**
 * Missing Compose API to parse a KeyShortcut from a string.
 */
fun String.toComposeKeyShortcut(): KeyShortcut {
    val parts = split('+')

    var ctrl = false
    var meta = false
    var alt = false
    var shift = false

    parts.dropLast(1).forEach { modifierString ->
        when (modifierString) {
            "Ctrl" -> ctrl = true
            "Meta" -> meta = true
            "Alt" -> alt = true
            "Shift" -> shift = true
            else -> throw IllegalArgumentException("Unknown modifier name: $modifierString")
        }
    }

    // TODO: Find a more thorough way to parse these.
    val key = when (val keyString = parts.last()) {
        "A" -> Key.A
        "N" -> Key.N
        "O" -> Key.O
        "S" -> Key.S
        else -> throw IllegalArgumentException("Unknown key name: $keyString")
    }

    return KeyShortcut(key = key, ctrl = ctrl, meta = meta, alt = alt, shift = shift)
}

fun KeyStroke.toComposeKeyShortcut(): KeyShortcut = KeyShortcut(
    key = Key(nativeKeyCode = keyCode),
    ctrl = (modifiers and InputEvent.CTRL_DOWN_MASK) != 0,
    meta = (modifiers and InputEvent.META_DOWN_MASK) != 0,
    alt = (modifiers and InputEvent.ALT_DOWN_MASK) != 0,
    shift = (modifiers and InputEvent.SHIFT_DOWN_MASK) != 0,
)

