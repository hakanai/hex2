@file:Suppress("ClassName")

package garden.ephemeral.hex.jna.win32.defs

import com.sun.jna.Native
import com.sun.jna.Pointer
import garden.ephemeral.hex.jna.types.BetterIntegerType

open class ULONG_PTR(value: ULong = 0U) : BetterIntegerType<ULONG_PTR>(Native.POINTER_SIZE, value.toLong(), unsigned = true) {
    fun toPointer(): Pointer = Pointer.createConstant(toLong())

    companion object {
        /**
         * Inverse of [ULONG_PTR.toPointer].
         */
        fun Pointer.toUlongPtr(): ULONG_PTR = ULONG_PTR(Pointer.nativeValue(this).toULong())
    }
}
