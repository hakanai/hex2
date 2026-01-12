package garden.ephemeral.hex.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.foundation.theme.ThemeDefinition
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme
import org.jetbrains.jewel.intui.standalone.theme.dark
import org.jetbrains.jewel.intui.standalone.theme.darkThemeDefinition
import org.jetbrains.jewel.intui.standalone.theme.light
import org.jetbrains.jewel.intui.standalone.theme.lightThemeDefinition
import org.jetbrains.jewel.intui.window.decoratedWindow
import org.jetbrains.jewel.intui.window.styling.dark
import org.jetbrains.jewel.intui.window.styling.defaults
import org.jetbrains.jewel.intui.window.styling.light
import org.jetbrains.jewel.intui.window.styling.lightWithLightHeader
import org.jetbrains.jewel.ui.ComponentStyling
import org.jetbrains.jewel.window.styling.DecoratedWindowStyle
import org.jetbrains.jewel.window.styling.TitleBarMetrics
import org.jetbrains.jewel.window.styling.TitleBarStyle

@Composable
fun deriveJewelThemeFromMaterialTheme(): Pair<ThemeDefinition, ComponentStyling> {
    // Corrected size for the caption buttons (Minimize / Maximize / Close).
    // (Sadly, not currently used on Windows.)
    val titleBarMetrics = TitleBarMetrics.defaults(
        titlePaneButtonSize = DpSize(56.dp, 34.dp)
    )

    return if (isSystemInDarkTheme()) {
        Pair(
            JewelTheme.darkThemeDefinition(),
            ComponentStyling.dark()
                .decoratedWindow(
                    windowStyle = DecoratedWindowStyle.dark(),
                    titleBarStyle = TitleBarStyle.dark(
                        metrics = titleBarMetrics,
                    ),
                )
        )
    } else {
        Pair(
            JewelTheme.lightThemeDefinition(),
            ComponentStyling.light()
                .decoratedWindow(
                    windowStyle = DecoratedWindowStyle.light(),
                    titleBarStyle = TitleBarStyle.lightWithLightHeader(
                        metrics = titleBarMetrics,
                    ),
                )
        )
    }
}

@Composable
fun GlobalAppThemeProvider(themeOption: ThemeOption = ThemeOption.SystemDefault, content: @Composable () -> Unit) {
    RefreshingSystemTheme(themeOption = themeOption) {
        val colorScheme: ColorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()

        MaterialTheme(colorScheme = colorScheme) {
            val (theme: ThemeDefinition, styling: ComponentStyling) = deriveJewelThemeFromMaterialTheme()

            IntUiTheme(theme = theme, styling = styling, swingCompatMode = true) {
                content()
            }
        }
    }
}
