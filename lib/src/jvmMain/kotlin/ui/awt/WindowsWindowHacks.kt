package garden.ephemeral.hex.ui.awt

import androidx.compose.ui.SystemTheme
import com.sun.jna.Native
import com.sun.jna.ptr.IntByReference
import garden.ephemeral.hex.jna.win32.defs.DWMWA_USE_IMMERSIVE_DARK_MODE
import garden.ephemeral.hex.jna.win32.defs.DWORD
import garden.ephemeral.hex.jna.win32.defs.DwmApi
import garden.ephemeral.hex.jna.win32.defs.HWND
import java.awt.Window

fun updateWindowThemeForWindows(window: Window, systemTheme: SystemTheme) {
    // It should be OK to call this directly from the composable function,
    // as it only gets called when the parameters have changed.
    try {
        val hWnd = HWND(Native.getWindowPointer(window))

        val darkMode = IntByReference(if (systemTheme == SystemTheme.Dark) 1 else 0)
        DwmApi.DwmSetWindowAttribute(
            hWnd,
            DWMWA_USE_IMMERSIVE_DARK_MODE,
            darkMode.pointer,
            DWORD(Integer.BYTES.toUInt())
        ).throwIfFailed()
    } catch (e: Exception) {
        println("Failed to enable dark title bar: ${e.message}")
        e.printStackTrace()
    }
}
