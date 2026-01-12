package garden.ephemeral.hex.jna.win32.util.ordinals

import com.sun.jna.Function
import com.sun.jna.InvocationMapper
import com.sun.jna.NativeLibrary
import garden.ephemeral.hex.jna.win32.defs.UxTheme
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Method

fun main() {
    val result = UxTheme.ShouldAppsUseDarkMode()
    println("result = $result")
}

private class FunctionInvocationHandler(
    private val library: NativeLibrary,
    private val function: Function,
) : InvocationHandler {
    // Options are poked in from the outside here.
    // args can be null if there are no args
    override fun invoke(proxy: Any, method: Method, args: Array<out Any?>?): Any? {
        return function.invoke(method.returnType, args, library.options)
    }
}

/**
 * Invocation mapper which uses an explicit [@Ordinal][Ordinal] annotation on all methods,
 * which specifies where the function sits in the list of functions.
 */
object OrdinalInvocationMapper : InvocationMapper {
    override fun getInvocationHandler(library: NativeLibrary, method: Method): InvocationHandler? {
        // If the @Ordinal annotation is missing, fall back to normal JNA logic
        val function = ordinalFunctionLookup(library, method)
            ?: return null

        // JNA caches these as part of FunctionInfo
        return FunctionInvocationHandler(library, function)
    }
}
