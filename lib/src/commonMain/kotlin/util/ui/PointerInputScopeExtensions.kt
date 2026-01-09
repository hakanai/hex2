package garden.ephemeral.hex.util.ui

import androidx.compose.foundation.gestures.awaitDragOrCancellation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.isShiftPressed

/**
 * Utility glue code to handle a combination of tap and drag events,
 * while making the calling side look less messy.
 *
 * @receiver the pointer input scope.
 * @param onDragStart a callback called when a drag has started.
 * @param onDrag a callback called multiple times during the drag.
 * @param onDragEnd a callback called when a drag ends.
 * @param onTap a callback called when a tap occurs.
 * @param onShiftedTapOrDrag a callback called when shift is held and either a tap or a drag occurs.
 */
suspend fun PointerInputScope.detectCombinedTapAndDragGestures(
    onDragStart: (PointerInputChange) -> Unit = {},
    onDrag: (PointerInputChange) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onTap: (PointerInputChange) -> Unit,
    onShiftedTapOrDrag: (PointerInputChange) -> Unit = {},
) = awaitEachGesture {
    val down = awaitFirstDown()
    val isShiftPressed = currentEvent.keyboardModifiers.isShiftPressed

    if (isShiftPressed) {
        while (true) {
            val change = awaitDragOrCancellation(pointerId = down.id) ?: break
            onShiftedTapOrDrag(change)
        }
    } else {
        val dragStart = awaitTouchSlopOrCancellation(pointerId = down.id) { change, _ ->
            change.consume()
            onDragStart(change)
        }

        if (dragStart != null) {
            while (true) {
                val change = awaitDragOrCancellation(pointerId = down.id) ?: break
                onDrag(change)
            }

            onDragEnd()
        } else {
            onTap(down)
        }
    }
}
