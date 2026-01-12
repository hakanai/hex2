package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import garden.ephemeral.hex.jna.loadNativeWin32

interface DwmApi : StdCallLibrary {

    /**
     * ```
     * HRESULT DwmSetWindowAttribute(
     *   [in] HWND    hwnd
     *   [in] DWORD   dwAttribute
     *   [in] LPCVOID pvAttribute
     *   [in] DWORD   cbAttribute
     * );
     * ```
     */
    fun DwmSetWindowAttribute(hWnd: HWND, dwAttribute: DWORD, pvAttribute: Pointer, cbAttribute: DWORD): HRESULT

    companion object : DwmApi by loadNativeWin32(name = "dwmapi")
}

//region enum DWMWINDOWATTRIBUTE

/**
 * [get] Is non-client rendering enabled/disabled
 */
inline val DWMWA_NCRENDERING_ENABLED get() = DWORD(1U)

/**
 * [set] DWMNCRENDERINGPOLICY - Non-client rendering policy
 */
inline val DWMWA_NCRENDERING_POLICY get() = DWORD(2U)

/**
 * [set] Potentially enable/forcibly disable transitions
 */
inline val DWMWA_TRANSITIONS_FORCEDISABLED get() = DWORD(3U)

/**
 * [set] Allow contents rendered in the non-client area to be visible on the DWM-drawn frame.
 */
inline val DWMWA_ALLOW_NCPAINT get() = DWORD(4U)

/**
 * [get] Bounds of the caption button area in window-relative space.
 */
inline val DWMWA_CAPTION_BUTTON_BOUNDS get() = DWORD(5U)

/**
 * [set] Is non-client content RTL mirrored
 */
inline val DWMWA_NONCLIENT_RTL_LAYOUT get() = DWORD(6U)

/**
 * [set] Force this window to display iconic thumbnails.
 */
inline val DWMWA_FORCE_ICONIC_REPRESENTATION get() = DWORD(7U)

/**
 * [set] Designates how Flip3D will treat the window.
 */
inline val DWMWA_FLIP3D_POLICY get() = DWORD(8U)

/**
 * [get] Gets the extended frame bounds rectangle in screen space
 */
inline val DWMWA_EXTENDED_FRAME_BOUNDS get() = DWORD(9U)

/**
 * [set] Indicates an available bitmap when there is no better thumbnail representation.
 */
inline val DWMWA_HAS_ICONIC_BITMAP get() = DWORD(10U)

/**
 * [set] Don't invoke Peek on the window.
 */
inline val DWMWA_DISALLOW_PEEK get() = DWORD(11U)

/**
 * [set] LivePreview exclusion information
 */
inline val DWMWA_EXCLUDED_FROM_PEEK get() = DWORD(12U)

/**
 * [set] Cloak or uncloak the window
 */
inline val DWMWA_CLOAK get() = DWORD(13U)

/**
 * [get] Gets the cloaked state of the window
 */
inline val DWMWA_CLOAKED get() = DWORD(14U)

/**
 * [set] BOOL, Force this window to freeze the thumbnail without live update
 */
inline val DWMWA_FREEZE_REPRESENTATION get() = DWORD(15U)

/**
 * [set] BOOL, Updates the window only when desktop composition runs for other reasons
 */
inline val DWMWA_PASSIVE_UPDATE_MODE get() = DWORD(16U)

/**
 * [set] BOOL, Allows the use of host backdrop brushes for the window.
 */
inline val DWMWA_USE_HOSTBACKDROPBRUSH get() = DWORD(17U)

// gap in the numbering here

/**
 * [set] BOOL, Allows a window to either use the accent color, or dark, according to the user Color Mode preferences.
 */
inline val DWMWA_USE_IMMERSIVE_DARK_MODE get() = DWORD(20U)

// gap in the numbering here

/**
 * [set] WINDOW_CORNER_PREFERENCE, Controls the policy that rounds top-level window corners
 */
inline val DWMWA_WINDOW_CORNER_PREFERENCE get() = DWORD(33U)

/**
 * [set] COLORREF, The color of the thin border around a top-level window
 */
inline val DWMWA_BORDER_COLOR get() = DWORD(34U)

/**
 * [set] COLORREF, The color of the caption
 */
inline val DWMWA_CAPTION_COLOR get() = DWORD(35U)

/**
 * [set] COLORREF, The color of the caption text
 */
inline val DWMWA_TEXT_COLOR get() = DWORD(36U)

/**
 * [get] UINT, width of the visible border around a thick frame window
 */
inline val DWMWA_VISIBLE_FRAME_BORDER_THICKNESS get() = DWORD(37U)

/**
 * [get, set] SYSTEMBACKDROP_TYPE, Controls the system-drawn backdrop material of a window, including behind the non-client area.
 */
inline val DWMWA_SYSTEMBACKDROP_TYPE get() = DWORD(38U)

// omitting DWMWA_LAST

//endregion
