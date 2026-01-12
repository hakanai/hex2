package garden.ephemeral.hex.util.ui

import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import javax.swing.KeyStroke

/**
 * Parses a Jewel keybinding from a string.
 */
fun String.toJewelKeybinding(): Set<String> {
    val parts = split('+')

    return parts.toSet()
}

/**
 * Converts a Swing keystroke to a Jewel keybinding.
 */
fun KeyStroke.toJewelKeybinding(): Set<String> = buildSet {
    if ((modifiers and InputEvent.CTRL_DOWN_MASK) != 0) {
        add("Ctrl")
    }
    if ((modifiers and InputEvent.META_DOWN_MASK) != 0) {
        add("Meta")
    }
    if ((modifiers and InputEvent.ALT_DOWN_MASK) != 0) {
        add("Alt")
    }
    if ((modifiers and InputEvent.SHIFT_DOWN_MASK) != 0) {
        add("Shift")
    }

    add(KeyEvent.getKeyText(keyCode))
}

