package garden.ephemeral.hex.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

/**
 * Updates the [LocalSystemTheme] provider while running the contained composable,
 * so that calls to `isSystemInDarkTheme()` get the actual current value, and not the
 * first value it ever fetched.
 *
 * As a bonus, allows forcing a specific theme.
 *
 * **Should be called as early as possible in the application.**
 *
 * @param themeOption an option to override which theme to use. If not specified, uses system theme.
 * @param content the content.
 */
@Composable
fun RefreshingSystemTheme(themeOption: ThemeOption = ThemeOption.SystemDefault, content: @Composable () -> Unit) {
    val systemThemeState = remember { mutableStateOf(fetchCurrentSystemTheme()) }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1.seconds)
            @OptIn(ExperimentalTime::class)
            systemThemeState.value = fetchCurrentSystemTheme()
        }
    }

    val systemThemeToUse = when (themeOption) {
        ThemeOption.Dark -> SystemTheme.Dark
        ThemeOption.Light -> SystemTheme.Light
        ThemeOption.SystemDefault -> systemThemeState.value
    }

    @OptIn(InternalComposeUiApi::class)
    CompositionLocalProvider(LocalSystemTheme provides systemThemeToUse) {
        content()
    }
}
