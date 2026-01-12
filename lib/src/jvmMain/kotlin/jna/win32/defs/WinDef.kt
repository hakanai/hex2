package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Pointer
import garden.ephemeral.hex.jna.types.BetterIntegerType
import garden.ephemeral.hex.jna.util.JNAOnly

/**
 * ```
 * typedef unsigned short WORD;
 * ```
 */
open class WORD(value: UShort = 0U) : BetterIntegerType<WORD>(SIZE, value.toLong(), unsigned = true) {
    @JNAOnly
    constructor() : this(0U)

    companion object {
        const val SIZE: Int = 2
    }
}

/**
 * ```
 * typedef unsigned int UINT;
 * ```
 */
open class UINT(value: UInt = 0U) : BetterIntegerType<UINT>(SIZE, value.toLong(), unsigned = true) {
    @JNAOnly
    constructor() : this(0U)

    companion object {
        const val SIZE: Int = 4
    }
}

/**
 * ```
 * typedef unsigned long DWORD;
 * ```
 */
open class DWORD(value: UInt = 0U) : BetterIntegerType<DWORD>(SIZE, value.toLong(), unsigned = true) {
    @JNAOnly
    constructor() : this(0U)

    val low: WORD
        get() = WORD(toUShort())

    val high: WORD
        get() = WORD((toUInt() shr 16).toUShort())

    fun isFlagSet(flag: DWORD): Boolean = (this.toInt() and flag.toInt()) != 0

    companion object {
        const val SIZE: Int = 4
    }
}

/**
 * ```
 * typedef HANDLE HWND;
 * ```
 */
class HWND : HANDLE {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
}

/**
 * ```
 * typedef HANDLE HINSTANCE;
 * ```
 */
open class HINSTANCE : HANDLE {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
}

/**
 * ```
 * typedef HINSTANCE HMODULE;
 * ```
 */
class HMODULE : HINSTANCE {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer = pointer)
}
