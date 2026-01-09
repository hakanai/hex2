package garden.ephemeral.hex.prototype

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.prototype.undecorated.BetterMenuBar
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    MaterialTheme(colorScheme = darkColorScheme()) {
        MainWindowMockup(onClose = ::exitApplication)
    }
}

@Composable
private fun MainWindowMockup(onClose: () -> Unit) {
    Window(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        onKeyEvent = { event ->
            false
        }
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                MainMenuBarMockup()

                // Nothing else inside
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrameWindowScope.MainMenuBarMockup() {
    BetterMenuBar {
        Menu(text = "File", mnemonic = 'f') {
            Item(text = "New", mnemonic = 'n', onClick = {})
            Item(text = "Open", mnemonic = 'o', onClick = {})
            Item(text = "Save", mnemonic = 's', onClick = {})
            Item(text = "Save As", mnemonic = 'a', onClick = {})
            Separator()
            Item(text = "Exit", mnemonic = 'x', onClick = {})
        }
        Menu(text = "Edit", mnemonic = 'e') {}
        Menu(text = "View", mnemonic = 'v') {}
    }
}
