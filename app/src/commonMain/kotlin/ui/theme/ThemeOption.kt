package garden.ephemeral.hex.ui.theme

import androidx.compose.runtime.Composable
import garden.ephemeral.hex.generated.resources.Res
import garden.ephemeral.hex.generated.resources.theme_dark
import garden.ephemeral.hex.generated.resources.theme_light
import garden.ephemeral.hex.generated.resources.theme_system_default
import garden.ephemeral.hex.util.Localizable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

enum class ThemeOption(private val stringResourceKey: StringResource) : Localizable {
    SystemDefault(Res.string.theme_system_default),
    Light(Res.string.theme_light),
    Dark(Res.string.theme_dark),
    ;

    override val localizedName: String
        @Composable
        get() = stringResource(stringResourceKey)
}
