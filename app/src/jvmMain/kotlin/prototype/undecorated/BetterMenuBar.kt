package garden.ephemeral.hex.prototype.undecorated

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Prototype menu bar for use on undecorated windows.
// Still missing:
// - Docs
// - Menus don't show the key shortcut
// - Styles that match anything other than Windows



@Composable
fun BetterMenuBar(modifier: Modifier = Modifier, content: @Composable BetterMenuBarScope.() -> Unit) {
    val menuItemColors = MenuDefaults.itemColors()
    val menuItemPadding = BetterMenuDefaults.itemPadding()

    CompositionLocalProvider(LocalTextStyle provides BetterMenuDefaults.textStyle()) {
        Row(
            modifier = modifier
                .background(MenuDefaults.containerColor),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val scope = BetterMenuBarScopeImpl(
                delegate = this,
                menuItemColors = menuItemColors,
                menuItemPadding = menuItemPadding,
            )
            scope.content()
        }
    }
}

interface BetterMenuBarScope : RowScope {
    @Composable
    fun Menu(
        text: String,
        mnemonic: Char?,
        enabled: Boolean = true,
        content: @Composable BetterMenuScope.() -> Unit,
    )
}

private class BetterMenuBarScopeImpl(
    delegate: RowScope,
    private val menuItemColors: MenuItemColors,
    private val menuItemPadding: PaddingValues,
) : BetterMenuBarScope, RowScope by delegate {
    @Composable
    override fun Menu(
        text: String,
        mnemonic: Char?,
        enabled: Boolean,
        content: @Composable (BetterMenuScope.() -> Unit)
    ) {
        TitledDropdownMenu(
            text = text,
            mnemonic = mnemonic,
            enabled = enabled,
            menuItemColors = menuItemColors,
            menuItemPadding = menuItemPadding,
            content = content,
        )
    }
}

/**
 * A dropdown menu and the title it drops down from, as a unit.
 */
@Composable
fun TitledDropdownMenu(
    text: String,
    mnemonic: Char?,
    enabled: Boolean,
    menuItemColors: MenuItemColors = MenuDefaults.itemColors(),
    menuItemPadding: PaddingValues = BetterMenuDefaults.itemPadding(),
    content: @Composable (BetterMenuScope.() -> Unit),
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier) {
        MenuItemLabel(
            text = text,
            mnemonic = mnemonic,
            enabled = enabled,
            containerColor = if (expanded) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
            colors = menuItemColors,
            padding = menuItemPadding,
            matchParentWidth = false,
            onClick = { expanded = !expanded },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.border(1.dp, Color.Green)
        ) {
            val scope = BetterMenuScopeImpl(
                delegate = this,
                menuItemColors = menuItemColors,
                menuItemPadding = menuItemPadding,
            )
            scope.content()
        }
    }
}

interface BetterMenuScope : ColumnScope {
    @Composable
    fun Item(
        text: String,
        mnemonic: Char?,
        enabled: Boolean = true,
        onClick: () -> Unit,
    )

    @Composable
    fun Separator()
}

private class BetterMenuScopeImpl(
    delegate: ColumnScope,
    private val menuItemColors: MenuItemColors,
    private val menuItemPadding: PaddingValues,
) : BetterMenuScope, ColumnScope by delegate {
    @Composable
    override fun Item(text: String, mnemonic: Char?, enabled: Boolean, onClick: () -> Unit) {
        MenuItemLabel(
            text = text,
            mnemonic = mnemonic,
            enabled = enabled,
            colors = menuItemColors,
            padding = menuItemPadding,
            matchParentWidth = true,
            onClick = onClick,
        )
    }

    @Composable
    override fun Separator() {
        HorizontalDivider()
    }
}

@Composable
private fun MenuItemLabel(
    text: String,
    mnemonic: Char?,
    enabled: Boolean,
    containerColor: Color = Color.Transparent,
    colors: MenuItemColors,
    padding: PaddingValues,
    matchParentWidth: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val modifier = if (matchParentWidth) Modifier.fillMaxWidth() else Modifier

    // TODO: Use the mnemonic

    Box(
        modifier = modifier
            .hoverable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, onClick = onClick)
            .background(containerColor)
            .padding(paddingValues = padding)
    ) {
        Text(
            text = text,
            color = if (enabled) colors.textColor else colors.disabledTextColor,
        )
    }
}
