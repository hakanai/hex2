package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import garden.ephemeral.hex.jna.loadNativeWin32Ordinal
import garden.ephemeral.hex.jna.util.JNAOnly
import garden.ephemeral.hex.jna.win32.util.ordinals.Ordinal


@Suppress("SpellCheckingInspection")
interface UxTheme : StdCallLibrary {

    /**
     * ```
     * HRESULT GetCurrentThemeName(
     *   [out] LPWSTR pszThemeFileName,
     *   [in]  int    cchMaxNameChars,
     *   [out] LPWSTR pszColorBuff,
     *   [in]  int    cchMaxColorChars,
     *   [out] LPWSTR pszSizeBuff,
     *   [in]  int    cchMaxSizeChars
     * );
     * ```
     */
    fun GetCurrentThemeName(
        pszThemeFileName: LPWSTR, cchMaxNameChars: Int,
        pszColorBuff: LPWSTR, cchMaxColorChars: Int,
        pszSizeBuff: LPWSTR, cchMaxSizeChar: Int
    ): HRESULT

    /**
     * ```
     * BOOL IsAppThemed();
     * ```
     */
    fun IsAppThemed(): Boolean

    /**
     * ```
     * BOOL IsThemeActive();
     * ```
     */
    fun IsThemeActive(): Boolean

    /**
     * ```
     * HTHEME GetWindowTheme(
     *   [in] HWND hwnd
     * );
     * ```
     */
    fun GetWindowTheme(hWnd: HWND?): HTHEME

    /**
     * ```
     * HRESULT SetWindowTheme(
     *   [in] HWND    hwnd,
     *   [in] LPCWSTR pszSubAppName,
     *   [in] LPCWSTR pszSubIdList
     * );
     * ```
     */
    fun SetWindowTheme(hWnd: HWND, pszSubAppName: String?, pszSubIdList: String?): HRESULT

    /**
     * ```
     * HTHEME OpenThemeData(
     *   [in] HWND    hwnd,
     *   [in] LPCWSTR pszClassList
     * );
     * ```
     */
    fun OpenThemeData(hWnd: HWND, pszClassList: String): HTHEME

    /**
     * ```
     * HTHEME OpenThemeDataEx(
     *   [in] HWND    hwnd,
     *   [in] LPCWSTR pszClassList,
     *   [in] DWORD   dwFlags
     * );
     * ```
     */
    fun OpenThemeData(hWnd: HWND, pszClassList: String, dwFlags: DWORD): HTHEME

    /**
     * ```
     * HRESULT CloseThemeData(
     *   [in] HTHEME hTheme
     * );
     * ```
     */
    fun CloseThemeData(hTheme: HTHEME): HRESULT

    /**
     * ```
     * HTHEME(WINAPI *)(HWND hWnd, LPCWSTR pszClassList)
     * ```
     */
    // TODO: Identical signature to OpenThemeData, is it the same?
    @Ordinal(49)
    fun OpenNcThemeData(hWnd: HWND, pszClassList: String): HTHEME

    /**
     * ```
     * void (WINAPI *)()
     * ```
     */
    @Ordinal(104)
    fun RefreshImmersiveColorPolicyState()

    /**
     * ```
     * bool (WINAPI *)(IMMERSIVE_HC_CACHE_MODE mode);
     * ```
     */
    @Ordinal(106)
    fun GetIsImmersiveColorUsingHighContrast(mode: IMMERSIVE_HC_CACHE_MODE)

    /**
     * ```
     * bool (WINAPI *)();
     * ```
     */
    @Ordinal(132)
    fun ShouldAppsUseDarkMode(): Boolean

    /**
     * ```
     * bool (WINAPI *)(HWND hWindow, bool allow);
     * ```
     */
    @Ordinal(133)
    fun AllowDarkModeForWindow(hWindow: HWND, allow: Boolean): Boolean

    /**
     * ```
     * bool (WINAPI *)(bool allow);
     * ```
     *
     * Only available if build number < 18334 !!
     */
    @Ordinal(135)
    fun AllowDarkModeForApp(allow: Boolean): Boolean

    /**
     * ```
     * void (WINAPI *)(PreferredAppMode mode);
     * ```
     *
     * Only available if build number >= 18334 !!
     */
    @Ordinal(135)
    fun SetPreferredAppMode(mode: PreferredAppMode)

    /**
     * void (WINAPI*)()
     */
    @Ordinal(136)
    fun FlushMenuThemes()

    /**
     * ```
     * bool (WINAPI *)(HWND hWnd);
     * ```
     */
    @Ordinal(137)
    fun IsDarkModeAllowedForWindow(hWnd: HWND): Boolean

    /**
     * ```
     * bool (WINAPI *)();
     * ```
     */
    @Ordinal(138)
    fun ShouldSystemUseDarkMode(): Boolean

    /**
     * ```
     * bool (WINAPI *)()
     * ```
     */
    @Ordinal(139)
    fun IsDarkModeAllowedForApp(): Boolean

    companion object : UxTheme by loadNativeWin32Ordinal(name = "uxtheme")

    /**
     * enum IMMERSIVE_HC_CACHE_MODE { IHCM_USE_CACHED_VALUE, IHCM_REFRESH };
     */
    enum class IMMERSIVE_HC_CACHE_MODE {
        IHCM_USE_CACHED_VALUE,
        IHCM_REFRESH,
    }

    /**
     * ```
     * enum PreferredAppMode { Default, AllowDark, ForceDark, ForceLight, Max };
     * ```
     */
    enum class PreferredAppMode {
        Default,
        AllowDark,
        ForceDark,
        ForceLight,
        Max,
    }
}

/**
 * ```
 * typedef HANDLE HTHEME;
 * ```
 */
class HTHEME : HANDLE {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
}
