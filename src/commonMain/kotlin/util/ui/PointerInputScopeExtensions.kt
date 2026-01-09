package garden.ephemeral.hex.util.ui

import androidx.compose.foundation.gestures.awaitDragOrCancellation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.isShiftPressed

fun AwaitPointerEventScope.detectCombinedTapAndDragGestures() =
    this.awaitEachGesture {
        val down = awaitFirstDown()
        val isShiftPressed = currentEvent.keyboardModifiers.isShiftPressed
        println("down = $down")

        if (isShiftPressed) {
            while (true) {
                val change = awaitDragOrCancellation(pointerId = down.id) ?: break
                state.extendSelection(
                    lead = currentScrollContext.getFileOffsetAtViewOffset(
                        change.position
                    )
                )
            }
        } else {
            val dragStart = awaitTouchSlopOrCancellation(pointerId = down.id) { change, _ ->
                change.consume()
                state.beginDraggedSelection(
                    anchor = currentScrollContext.getFileOffsetAtViewOffset(
                        change.position
                    )
                )
            }

            if (dragStart != null) {
                while (true) {
                    val change = awaitDragOrCancellation(pointerId = down.id) ?: break
                    state.extendDraggedSelection(
                        lead = currentScrollContext.getFileOffsetAtViewOffset(
                            change.position
                        )
                    )
                }

                state.cancelDraggedSelection()
            } else {
                state.beginSelection(
                    anchor = currentScrollContext.getFileOffsetAtViewOffset(
                        down.position
                    )
                )
            }
        }
    }
