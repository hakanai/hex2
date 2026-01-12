package garden.ephemeral.hex.ui.awt

import androidx.compose.ui.SystemTheme
import java.awt.Window

fun updateWindowThemeForMacOS(window: Window, systemTheme: SystemTheme) {

    println("No dark mode support for macOS yet, but read the comments here to know your options.")

    // Options?

    //  1. systemProperty("apple.awt.application.appearance", ...)
    //      - force light: "NSAppearanceNameAqua"
    //      - force dark: "NSAppearanceNameDarkAqua"
    //      - follow system: "system"
    //      - System properties are risky at best to change at runtime and best set from build script.
    //        We want some apps where you can change the theme inside the app, and having settings
    //        which force app restart sucks.

    //  2. rootPane.putClientProperty("apple.awt.windowAppearance", "NSAppearanceNameDarkAqua")
    //      - same options as the system property
    //      - Better than the system property because it supports per-window, so the code
    //        can be placed directly in this method, where it should be.
    //      - Seems to only exist in JetBrainsRuntime. I'd jump at that, but
    //        they don't have a build for anything from JDK 22 to 24.

}
