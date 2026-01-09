package garden.ephemeral.hex.prototype

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.mainwindow.MainMenuBar
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    val appState = remember { AppState() }
    MaterialTheme(colorScheme = darkColorScheme()) {
        MainWindowMockup(appState = appState, onClose = ::exitApplication)
    }
}

@Composable
private fun MainWindowMockup(appState: AppState, onClose: () -> Unit) {
    Window(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        onKeyEvent = { event ->
            false
        }
    ) {
        MainMenuBar(appState)

        val tabs = listOf(
            TabModel(title = "One.hex"),
            TabModel(title = "Two.hex"),
            TabModel(title = "Three.hex"),
            TabModel(title = "Four.hex"),
            TabModel(title = "Five.hex"),
        )
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        Surface {
            Column(modifier = Modifier.fillMaxHeight()) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                ) {
                    tabs.forEachIndexed { tabIndex, tabModel ->
                        Tab(
                            selected = tabIndex == selectedTabIndex,
                            onClick = { selectedTabIndex = tabIndex },
                            text = {
                                Text(text = tabModel.title)
                            }
                        )
                    }
                }

                Box(modifier = Modifier.padding(16.dp)) {
                    if (tabs.isNotEmpty()) {
                        TabContent(tab = tabs[selectedTabIndex.coerceIn(tabs.indices)])
                    } else {
                        NoTabsContent()
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContent(tab: TabModel) {
    Text(text = "Content of ${tab.title}")
}

@Composable
private fun NoTabsContent() {
    Text(text = "No tabs to show")
}

data class TabModel(val title: String)
