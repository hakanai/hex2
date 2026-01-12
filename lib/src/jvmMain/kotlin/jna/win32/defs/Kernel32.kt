@file:Suppress("FunctionName")

package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.LastErrorException
import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import garden.ephemeral.hex.jna.loadNativeWin32

interface Kernel32 : StdCallLibrary {
    /**
     * ```
     * HMODULE LoadLibraryW(
     *   [in] LPCWSTR lpLibFileName
     * );
     * ```
     */
    @Throws(LastErrorException::class)
    fun LoadLibrary(lpLibFileName: String): HMODULE

    /**
     * ```
     * HMODULE LoadLibraryExW(
     *   [in] LPCWSTR lpLibFileName,
     *        HANDLE  hFile,
     *   [in] DWORD   dwFlags
     * );
     * ```
     */
    @Throws(LastErrorException::class)
    fun LoadLibraryEx(lpLibFileName: String, hFile: HANDLE, dwFlags: DWORD): HMODULE

    /**
     * ```
     * HMODULE GetModuleHandleA(
     *   [in, optional] LPCSTR lpModuleName
     * );
     * ```
     */
    @Throws(LastErrorException::class)
    fun GetModuleHandle(lpModuleName: String): HMODULE

    /**
     * ```
     * FARPROC GetProcAddress(
     *   [in] HMODULE hModule,
     *   [in] LPCSTR  lpProcName
     * );
     * ```
     *
     * (but abusing the type system to pass int, to get functions by their ordinal.)
     */
    @Throws(LastErrorException::class)
    fun GetProcAddress(hModule: HMODULE?, ordinal: Int): Pointer?

    /**
     * ```
     * BOOL FreeLibrary(
     *   [in] HMODULE hLibModule
     * );
     * ```
     */
    @Throws(LastErrorException::class)
    fun FreeLibrary(hLibModule: HMODULE): Boolean

    companion object : Kernel32 by loadNativeWin32(name = "kernel32")
}
