package garden.ephemeral.hex.ui.titlebar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.jetbrains.jewel.foundation.ExperimentalJewelApi
import org.jetbrains.jewel.intui.standalone.styling.Undecorated
import org.jetbrains.jewel.ui.component.styling.DropdownMetrics
import org.jetbrains.jewel.ui.component.styling.DropdownStyle
import org.jetbrains.jewel.ui.component.styling.LocalUndecoratedDropdownStyle

@Composable
private fun deriveMenuBarDropdownStyle(): DropdownStyle {
    val baseStyle = if (isSystemInDarkTheme()) DropdownStyle.Undecorated.dark() else DropdownStyle.Undecorated.light()

    return DropdownStyle(
        colors = baseStyle.colors,
        metrics = DropdownMetrics(
            arrowMinSize = DpSize.Zero, // Kill the size
            minSize = baseStyle.metrics.minSize.copy(width = 0.dp),
            cornerSize = baseStyle.metrics.cornerSize,
            contentPadding = PaddingValues(start = 14.dp, end = 15.dp, top = 10.dp, bottom = 8.dp),
            borderWidth = baseStyle.metrics.borderWidth,
        ),
        icons = baseStyle.icons,
        // TODO: We want a way to pass a Shape into this guy, or, JetBrains should use
        //       the correct shape in the first place.
        menuStyle = baseStyle.menuStyle,
    )
}

@OptIn(ExperimentalJewelApi::class)
@Composable
fun JewelMenuBar(
    enabled: Boolean = true,
    mnemonicsVisible: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable JewelMenuBarScope.() -> Unit,
) {
    // Setting it in as the provider for any lookups inside the menu.
    CompositionLocalProvider(LocalUndecoratedDropdownStyle provides deriveMenuBarDropdownStyle()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
        ) {
            val scope = JewelMenuBarScope(menuBarEnabled = enabled, mnemonicsVisible = mnemonicsVisible)
            scope.content()
        }
    }
}
