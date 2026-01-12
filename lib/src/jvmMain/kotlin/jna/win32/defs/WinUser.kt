package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import com.sun.jna.Structure

val SPI_GETHIGHCONTRAST = UINT(0x0042U)
val SPI_SETHIGHCONTRAST = UINT(0x0043U)

/**
 * ```
 * struct HIGHCONTRASTA {
 *   UINT  cbSize;
 *   DWORD dwFlags;
 *   LPSTR lpszDefaultScheme;
 * }
 * ```
 */
@Structure.FieldOrder("cbSize", "dwFlags", "lpszDefaultScheme")
class HIGHCONTRASTA(p: Pointer? = null) : Structure(p) {
    @JvmField
    var cbSize = UINT()
    @JvmField
    var dwFlags = DWORD()
    @JvmField
    var lpszDefaultScheme: LPSTR? = null
}

/**
 * ```
 * struct HIGHCONTRASTW {
 *   UINT   cbSize;
 *   DWORD  dwFlags;
 *   LPWSTR lpszDefaultScheme;
 * }
 * ```
 */
@Structure.FieldOrder("cbSize", "dwFlags", "lpszDefaultScheme")
class HIGHCONTRASTW(p: Pointer? = null) : Structure(p) {
    @JvmField
    var cbSize = UINT()
    @JvmField
    var dwFlags = DWORD()
    @JvmField
    var lpszDefaultScheme: LPWSTR? = null
}

// High contrast flags
val HCF_HIGHCONTRASTON        = DWORD(0x00000001U)
val HCF_AVAILABLE             = DWORD(0x00000002U)
val HCF_HOTKEYACTIVE          = DWORD(0x00000004U)
val HCF_CONFIRMHOTKEY         = DWORD(0x00000008U)
val HCF_HOTKEYSOUND           = DWORD(0x00000010U)
val HCF_INDICATOR             = DWORD(0x00000020U)
val HCF_HOTKEYAVAILABLE       = DWORD(0x00000040U)
val HCF_OPTION_NOTHEMECHANGE  = DWORD(0x00001000U)


