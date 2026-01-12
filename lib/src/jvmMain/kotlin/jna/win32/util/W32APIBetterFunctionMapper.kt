package garden.ephemeral.hex.jna.win32.util

import com.sun.jna.FunctionMapper
import com.sun.jna.NativeLibrary
import com.sun.jna.win32.StdCallLibrary
import com.sun.jna.win32.W32APIFunctionMapper
import garden.ephemeral.hex.jna.util.BetterFunctionMapper
import java.lang.reflect.Method

/**
 * Behaves like W32APIFunctionMapper, except that it implements [BetterFunctionMapper]
 * instead of [FunctionMapper].
 */
sealed class W32APIBetterFunctionMapper private constructor(private val suffix: String) : BetterFunctionMapper {
    override fun getFunctionName(library: NativeLibrary, method: Method, name: String): String {
        if (!name.endsWith("W") && !name.endsWith("A")) {
            try {
                val function = library.getFunction(name + suffix, StdCallLibrary.STDCALL_CONVENTION)
                return function.name
            } catch (_: UnsatisfiedLinkError) {
                // ignore and let caller use undecorated name
            }
        }
        return name
    }

    /**
     * Implementation which tries to add a "W" to function names, for Unicode.
     */
    object Unicode : W32APIBetterFunctionMapper("W")

    /**
     * Implementation which tries to add a "A" to function names, for ASCII/ANSI.
     */
    object Ascii : W32APIBetterFunctionMapper("A")


    companion object {
        /**
         * Picks one of the implementations based on which mapper is passed in.
         * Will fail if passed anything other than an expected [W32APIFunctionMapper] implementation.
         */
        fun equivalentTo(functionMapper: FunctionMapper): BetterFunctionMapper = when (functionMapper) {
            W32APIFunctionMapper.UNICODE -> Unicode
            W32APIFunctionMapper.ASCII -> Ascii
            else -> throw UnsupportedOperationException("No equivalent for this function mapper yet: $functionMapper")
        }
    }
}