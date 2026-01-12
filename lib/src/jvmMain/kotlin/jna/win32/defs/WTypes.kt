@file:Suppress("SpellCheckingInspection")

package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import garden.ephemeral.hex.jna.types.BetterPointerType
import garden.ephemeral.hex.jna.util.JNAOnly

/**
 * ```
 * typedef CHAR *LPSTR;
 * ```
 */
open class LPSTR : BetterPointerType<String> {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
    constructor(value: String) : super(value = value, valueSize = value.length + 1L)

    override fun loadValue(pointer: Pointer): String = pointer.getString(0)

    override fun storeValue(value: String, pointer: Pointer) = pointer.setString(0, value)
}

/**
 * ```
 * typedef WCHAR *LPWSTR;
 * ```
 */
open class LPWSTR : BetterPointerType<String> {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
    constructor(value: String) : super(value = value, valueSize = value.length + 1L)

    override fun loadValue(pointer: Pointer): String = pointer.getWideString(0L)

    override fun storeValue(value: String, pointer: Pointer) = pointer.setWideString(0L, value)
}
