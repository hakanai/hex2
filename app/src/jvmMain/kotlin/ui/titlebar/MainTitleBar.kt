package garden.ephemeral.hex.ui.titlebar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sun.jna.Platform
import garden.ephemeral.hex.ui.AppState
import garden.ephemeral.hex.ui.mainwindow.MainMenuBar
import org.jetbrains.jewel.ui.component.Text
import org.jetbrains.jewel.ui.component.plus
import org.jetbrains.jewel.window.DecoratedWindowScope
import org.jetbrains.jewel.window.TitleBar

@Composable
fun DecoratedWindowScope.MainTitleBar(appState: AppState, menuMnemonicsVisible: Boolean = false) {
    // The padding at the end makes sense, that's just to dodge the caption buttons.
    // The padding at the _start_ is surprising. However, perhaps it's a cunning trick
    // to allow calling code to just add the same padding at the start and end.
    // That makes things easier when supporting RTL languages.
    fun Modifier.osSpecificPaddingHack() = when {
        Platform.isWindows() -> this.padding(start = 70.dp, end = 70.dp)
        else -> this
    }

    TitleBar {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .osSpecificPaddingHack()
                .padding(start = 16.dp),
        ) {
            MainAppIcon(
                modifier = Modifier.alignBy(BottomEdgeOfIcon)
            )

            Text(
                text = title,
                modifier = Modifier.alignByBaseline(),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = LocalTextStyle.current.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = LocalTextStyle.current.fontSize + 2.sp,
                ),
            )

            MainMenuBar(
                appState,
                menuMnemonicsVisible,
                modifier = Modifier.alignByBaseline(),
            )
        }
    }
}
