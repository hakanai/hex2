package garden.ephemeral.hex.prototype.undecorated

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import garden.ephemeral.hex.Branding
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.app_icon
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.prototype.undecorated.MainWindowDefaults.AppIconPadding
import garden.ephemeral.hex.prototype.undecorated.MainWindowDefaults.AppIconSize
import org.jetbrains.compose.resources.painterResource
import java.awt.Image
import java.awt.image.BufferedImage

fun main() = application {
    val appState = remember { AppState() }
    MaterialTheme(colorScheme = darkColorScheme()) {
        MainWindowMockup(appState = appState, onClose = ::exitApplication)
    }
}

@Suppress("MayBeConstant")
object MainWindowDefaults {
    val CornerRadius = 8.dp
    val BorderOpacity = 0.39f
    val DividerOpacity = 0.39f

    val AppIconPadding = PaddingValues(horizontal = 8.dp)
    val AppIconSize = DpSize(width = 16.dp, height = 16.dp)

    // Same as Notepad, Settings, Calculator, etc.
    val CaptionButtonSize get() = DpSize(width = 56.dp, height = 34.dp)

    // Visually comes out to 10~12 dp, roughly the same as Notepad and others
    val CaptionButtonIconSize get() = DpSize(width = 16.dp, height = 16.dp)

    // Adjusted so that you get #C42B1C when hovered (the color used by Windows native apps)
    val CaptionButtonCloseHoverColor = Color(red = 193, green = 27, blue = 11)
}

@Composable
private fun MainWindowMockup(appState: AppState, onClose: () -> Unit) {
    Window(
        onCloseRequest = onClose,
        title = Branding.AppName,
        icon = painterResource(Res.drawable.app_icon),
        undecorated = true,
        transparent = true,
        onKeyEvent = { event ->
            false
        }
    ) {
        val shape = RoundedCornerShape(size = MainWindowDefaults.CornerRadius)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = MainWindowDefaults.BorderOpacity),
                    shape = shape,
                )
                .padding(1.dp)
                .clip(shape = shape)
        ) {
            Column {
                MainTitleBarMockup(onClick = { TODO() })

                // MainMenuBarMockup()

                // nothing else inside
            }
        }
    }
}


@Composable
private fun FrameWindowScope.MainTitleBarMockup(
    showTitle: Boolean = false,
    onClick: () -> Unit
) = WindowDraggableArea {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MenuDefaults.containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                painter = window.iconImage.toBufferedImage().toPainter(),
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(AppIconPadding)
                    .requiredSize(AppIconSize),
            )

            if (showTitle) {
                Text(
                    text = window.title ?: "",
                    modifier = Modifier.padding(start = 10.dp, bottom = 4.dp, top = 4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                )
            }

            MainMenuBarMockup(modifier = Modifier.weight(1.0f))

            Spacer(Modifier.weight(1f))

            CaptionButtons()
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary.copy(alpha = MainWindowDefaults.DividerOpacity)
        )
    }
}

private fun Image.toBufferedImage(): BufferedImage =
    this as? BufferedImage
        ?: BufferedImage(this.getWidth(null), this.getHeight(null), BufferedImage.TYPE_INT_ARGB).apply {
            val g = createGraphics()
            try {
                g.drawImage(this@toBufferedImage, 0, 0, null)
            } finally {
                g.dispose()
            }
        }

@Composable
private fun CaptionButtons() {
    Row {
        CaptionButton(
            icon = Icons.Default.Minimize,
            contentDescription = "Minimize",
        ) {
            TODO()
        }

        // Abusing CropSquare because it looks more like Maximize than Maximize does.
        CaptionButton(
            icon = Icons.Default.CropSquare,
            contentDescription = "Maximize",
        ) {
            TODO()
        }

        CaptionButton(
            icon = Icons.Default.Close,
            contentDescription = "Close",
            hoverColor = MainWindowDefaults.CaptionButtonCloseHoverColor
        ) {
            TODO()
        }
    }
}

@Composable
private fun CaptionButton(
    icon: ImageVector,
    contentDescription: String,
    hoverColor: Color = Color.Transparent,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .background(if (isHovered) hoverColor else Color.Transparent)
            .requiredSize(MainWindowDefaults.CaptionButtonSize),
        colors = IconButtonDefaults.iconButtonColors(),
        interactionSource = interactionSource,
        shape = RectangleShape,
    ) {
        Icon(
            modifier = Modifier.requiredSize(MainWindowDefaults.CaptionButtonIconSize),
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrameWindowScope.MainMenuBarMockup(modifier: Modifier) {
    BetterMenuBar(modifier = modifier) {
        Menu(text = "File", mnemonic = 'f') {}
        Menu(text = "Edit", mnemonic = 'e') {}
        Menu(text = "View", mnemonic = 'v') {}
    }
}
