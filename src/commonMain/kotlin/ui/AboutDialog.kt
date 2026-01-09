package garden.ephemeral.hex.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.rememberDialogState
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.about_short
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.generated.resources.app_icon_no_background
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AboutDialog(visible: Boolean, onCloseRequest: () -> Unit) {
    if (visible) {
        DialogWindow(
            onCloseRequest = onCloseRequest,
            // TODO: Can we still get a sensible position?
//            state = rememberDialogState(position = getCenteredPosition()),
            state = rememberDialogState(),
            title = stringResource(Res.string.about_short),
            icon = painterResource(Res.drawable.app_icon),
            resizable = false,
            onKeyEvent = onKeyEvent@ { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    onCloseRequest()
                    return@onKeyEvent true
                }

                false
            },
        ) {
            About(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
    }
}

//@Composable
//private fun FrameWindowScope.getCenteredPosition(): WindowPosition =
//    window.locationOnScreen.let { locationOnScreen ->
//        with(LocalDensity.current) {
//            val width = window.width.toDp()
//            val height = window.height.toDp()
//            val offsetX = (width - 400.dp) / 2
//            val offsetY = (height - 300.dp) / 2
//            WindowPosition.Absolute(
//                x = (locationOnScreen.x.toDp() + offsetX),
//                y = (locationOnScreen.y.toDp() + offsetY),
//            )
//        }
//    }

@Composable
private fun About(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(Res.drawable.app_icon_no_background),
            contentDescription = null,
            modifier = Modifier.size(96.dp)
        )
        Text(
            text = Branding.AppName,
            modifier = Modifier.padding(top = 16.dp),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineLarge,
        )

        // TODO: Version numbers using konfig?
//        Text(
//            text = "$VERSION ($BUILD_NUMBER)",
//            color = MaterialTheme.colorScheme.onSurface
//        )

        // TODO: Do we need the platform info?
//        Text(
//            text = platformName,
//            style = MaterialTheme.typography.bodySmall,
//            textAlign = TextAlign.Center,
//            color = MaterialTheme.colorScheme.onSurface
//        )
    }
}

