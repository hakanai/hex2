package garden.ephemeral.hex.ui.titlebar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import garden.ephemeral.hex.util.ui.TextWithMnemonic
import garden.ephemeral.hex.util.ui.textWithMnemonic
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.jewel.foundation.ExperimentalJewelApi
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.ui.component.Dropdown
import org.jetbrains.jewel.ui.component.styling.LocalUndecoratedDropdownStyle
import org.jetbrains.jewel.ui.theme.dropdownStyle

interface JewelMenuBarScope {
    @Composable
    fun Menu(
        textWithMnemonic: TextWithMnemonic,
        enabled: Boolean = true,
        content: suspend JewelMenuScope.() -> Unit,
    )

    @Composable
    fun Menu(
        textWithMnemonic: String,
        enabled: Boolean = true,
        content: suspend JewelMenuScope.() -> Unit,
    ) =
        Menu(textWithMnemonic(textWithMnemonic), enabled, content)

    @Composable
    fun Menu(
        textWithMnemonic: StringResource,
        enabled: Boolean = true,
        content: suspend JewelMenuScope.() -> Unit,
    ) =
        Menu(textWithMnemonic(textWithMnemonic), enabled, content)
}

internal class JewelMenuBarScopeImpl(private val menuBarEnabled: Boolean, private val mnemonicsVisible: Boolean) :
    JewelMenuBarScope {
    @OptIn(ExperimentalJewelApi::class, ExperimentalFoundationApi::class)
    @Composable
    override fun Menu(
        textWithMnemonic: TextWithMnemonic,
        enabled: Boolean,
        content: suspend JewelMenuScope.() -> Unit,
    ) {
        // No direct accessor, so we have this cursed flow:
        val cornerSize = with(LocalDensity.current) {
            JewelTheme.dropdownStyle.metrics.cornerSize
                .toPx(Size(1000f, 1000f), this)
                .toDp()
        }

        @Suppress("UnstableApiUsage")
        Dropdown(
            enabled = enabled && menuBarEnabled,
            style = LocalUndecoratedDropdownStyle.current,
            menuContent = {
                // A passive item that does nothing but take up some space at the top,
                // so that code below can clip it off the screen.
                passiveItem {
                    Spacer(Modifier.height(cornerSize))
                }

                val scope = JewelMenuScope(scope = this, mnemonicsVisible = mnemonicsVisible)
                runBlocking {
                    scope.content()
                }
            },
            menuModifier = Modifier
                .clipToBounds()
                .offset(y = -cornerSize),
        ) {
            MenuItemView(textWithMnemonic, mnemonicsVisible)
        }
    }
}

fun JewelMenuBarScope(menuBarEnabled: Boolean, mnemonicsVisible: Boolean): JewelMenuBarScope =
    JewelMenuBarScopeImpl(menuBarEnabled = menuBarEnabled, mnemonicsVisible = mnemonicsVisible)
