package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import garden.ephemeral.hex.jna.loadNativeWin32

interface User32 : StdCallLibrary {

    /**
     * ```
     * BOOL SystemParametersInfoW(
     *   [in]      UINT  uiAction,
     *   [in]      UINT  uiParam,
     *   [in, out] PVOID pvParam,
     *   [in]      UINT  fWinIni
     * );
     * ```
     */
    fun SystemParametersInfo(uiAction: UINT, uiParam: UINT, pvParam: Pointer, fWinIni: UINT): Boolean

    //    /**
//     * ```
//     * BOOL SetWindowCompositionAttribute(
//     *        HWND hwnd,
//     *   [IN] const WINDOWCOMPOSITIONATTRIBDATA* pwcad
//     * );
//     * ```
//     */
//    // signature: BOOL (WINAPI *)(HWND hWnd, WINDOWCOMPOSITIONATTRIBDATA*);
//    fun SetWindowCompositionAttribute(hWnd: WinDef.HWND, pwcad: WINDOWCOMPOSITIONATTRIBDATA)

    companion object : User32 by loadNativeWin32(name = "user32")
}
