package garden.ephemeral.hex

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.mainwindow.MainMenuBar
import garden.ephemeral.hex.ui.mainwindow.MainWindowState
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    MaterialTheme(colorScheme = darkColorScheme()) {
        MainWindowMockup(state = mainWindowState, appState = appState, onClose = ::exitApplication)

    }
}

@Composable
fun MainWindowMockup(state: MainWindowState?, appState: AppState, onClose: () -> Unit) {
    Window(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        onKeyEvent = { event ->
            println("MainWindow's onKeyEvent: $event")
            false
        }
    ) {
        MainMenuBar(appState)

        val tabs = listOf("One.hex", "Two.hex", "Three.hex", "Four.hex", "Five.hex")
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        TabRow(
            selectedTabIndex = selectedTabIndex,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                )
            }
        ) { // this is FrameWindowScope
            tabs.forEachIndexed { tabIndex, tabTitle ->
                Tab(
                    selected = tabIndex == selectedTabIndex,
                    onClick = { selectedTabIndex = tabIndex },
                    text = {
                        Text(text = tabTitle)
                    }
                )
            }
        }

        Surface(modifier = Modifier.fillMaxSize()) {
            // No content
        }
    }
}
