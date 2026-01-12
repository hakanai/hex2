package garden.ephemeral.hex.util

import androidx.compose.runtime.Composable

/**
 * Interface for objects which have a localized name.
 *
 * Because this is UI code, we can assume the default locale is the only
 * locale we need to worry about. A common version of the same class would
 * need to accept the locale somehow.
 */
interface Localizable {
    /**
     * The localized name of this thing.
     */
    val localizedName: String
        @Composable
        get
}
