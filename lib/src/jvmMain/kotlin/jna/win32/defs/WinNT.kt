package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.FromNativeContext
import com.sun.jna.LastErrorException
import com.sun.jna.Native
import com.sun.jna.Pointer
import garden.ephemeral.hex.jna.types.BetterNativeLong
import garden.ephemeral.hex.jna.types.OpaquePointerType
import garden.ephemeral.hex.jna.util.JNAOnly

/**
 * ```
 * typedef LONG HRESULT;
 * ```
 */
class HRESULT(value: Long = 0) : BetterNativeLong(value) {
    fun failed(): Boolean {
        return toInt() < 0
    }

    fun succeeded(): Boolean {
        return toInt() >= 0
    }

    /**
     * Throws an exception if the result indicates failure.
     *
     * @throws LastErrorException if an error occurred.
     * @return `this`, for chaining.
     */
    fun throwIfFailed(): HRESULT {
        if (failed()) {
            throw LastErrorException(Native.getLastError())
        }
        return this
    }

    companion object {
        val S_OK = HRESULT(0)
        val S_FALSE = HRESULT(1)
    }
}

/**
 * ```
 * typedef PVOID HANDLE;
 * ```
 */
open class HANDLE : OpaquePointerType {
    @JNAOnly
    internal constructor() : super()

    constructor(pointer: Pointer) : super(pointer)

    // No get and set for the value, because this is not a real pointer.

    override fun fromNative(nativeValue: Any?, context: FromNativeContext?): Any? {
        val obj: Any? = super.fromNative(nativeValue, context)
        if (obj == INVALID_HANDLE_VALUE) {
            return INVALID_HANDLE_VALUE
        }
        return obj
    }
}
