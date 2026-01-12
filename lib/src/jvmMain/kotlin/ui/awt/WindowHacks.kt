package garden.ephemeral.hex.ui.awt

import androidx.compose.ui.SystemTheme
import com.sun.jna.Platform
import java.awt.Window

fun updateWindowTheme(window: Window, systemTheme: SystemTheme) {

    // TODO: Ideally, we should have windowsMain, macOSMain, linuxMain source sets,
    //       so we can use expect/actual for this sort of thing.
    //       For now, we just have each in its own file so that the code only loads when it's called.

    if (Platform.isWindows()) {
        updateWindowThemeForWindows(window = window, systemTheme = systemTheme)
    } else if (Platform.isMac()) {
        updateWindowThemeForMacOS(window = window, systemTheme = systemTheme)
    } else {
        println("No dark mode support for your platform yet (os.name: ${System.getProperty("os.name")})")
    }
}
