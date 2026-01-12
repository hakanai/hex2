package garden.ephemeral.hex.ui.titlebar

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.dp
import org.jetbrains.jewel.ui.component.Icon
import org.jetbrains.jewel.window.TitleBarScope
import kotlin.math.max

/**
 * Alignment line aligning with the bottom edge of the icon.
 */
val BottomEdgeOfIcon = HorizontalAlignmentLine(merger = { old, new -> max(old, new) })

@Composable
fun TitleBarScope.MainAppIcon(modifier: Modifier = Modifier) {
    val painter = icon ?: return

    Layout(
        content = {
            Icon(
                painter = painter,
                "App icon",
                modifier = Modifier
                    // "The size of the window icon is 16px by 16px."
                    .requiredSize(16.dp, 16.dp)
            )
        },
        modifier = modifier,
    ) { measurables, constraints ->
        check(measurables.size == 1)
        val placeables = measurables.map { it.measure(constraints) }

        // No need to pad in the X direction because the title bar spacing takes care of that.
        val iconPlaceable = placeables[0]
        val y = (constraints.maxHeight - iconPlaceable.height) / 2

        layout(
            iconPlaceable.width, constraints.maxHeight,
            alignmentLines = mapOf(BottomEdgeOfIcon to (y + iconPlaceable.height))
        ) {
            iconPlaceable.place(0, y)
        }
    }
}
